const http = require("node:http");
const { generateKeyPairSync } = require("node:crypto");
const { resolve } = require("node:path");
const { pathToFileURL } = require("node:url");
const { initializeApp, cert } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore } = require("firebase-admin/firestore");
const { createBackend } = require("../backend");

const projectId = "demo-utechat";
const host = "127.0.0.1";
const runWeb = process.argv.includes("--web");
if (runWeb && (process.env.GCLOUD_PROJECT !== projectId ||
    process.env.FIREBASE_AUTH_EMULATOR_HOST !== `${host}:9099` ||
    process.env.FIRESTORE_EMULATOR_HOST !== `${host}:8080`)) {
  throw new Error("Start the OTP demo with firebase emulators:exec --project demo-utechat.");
}
process.env.FIREBASE_AUTH_EMULATOR_HOST = "127.0.0.1:9099";
process.env.FIRESTORE_EMULATOR_HOST = "127.0.0.1:8080";
const privateKey = generateKeyPairSync("rsa", { modulusLength: 2048 })
  .privateKey.export({ format: "pem", type: "pkcs8" });
const app = initializeApp({
  projectId,
  credential: cert({ projectId, clientEmail: "demo@demo-utechat.iam.gserviceaccount.com", privateKey })
});
const backend = createBackend({
  auth: getAuth(app),
  db: getFirestore(app),
  phoneAuthEnabled: true,
  mintToken() { throw new Error("Calls are unavailable in the phone-auth demo."); },
  messaging: { async sendEachForMulticast({ tokens }) { return { responses: tokens.map(() => ({ success: true })) }; } }
});
const server = http.createServer(backend.handle);
let web;
async function start() {
  await new Promise((ready, failed) => {
    server.once("error", failed);
    server.listen(8879, host, ready);
  });
  console.log(`UTEChat OTP demo backend on http://${host}:8879`);
  if (!runWeb) return;
  const root = resolve(__dirname, "../../../web");
  process.env.VITE_USE_EMULATORS = "1";
  process.env.VITE_EMULATOR_PROJECT = projectId;
  process.env.UTECHAT_DEV_BACKEND = `http://${host}:8879`;
  const { createServer } = await import(pathToFileURL(require.resolve("vite", { paths: [root] })).href);
  web = await createServer({ root, server: { host, port: 5178, strictPort: true } });
  await web.listen();
  console.log(`\nUTEChat OTP Demo: http://${host}:5178/`);
  console.log('After requesting a code, find "To verify the phone number ... use the code ..." in this window.\n');
}

async function stop() {
  backend.close();
  await web?.close();
  server.close(() => process.exit(0));
}
process.on("SIGINT", stop);
process.on("SIGTERM", stop);
start().catch(error => {
  console.error(error.message);
  void web?.close();
  server.close();
  process.exitCode = 1;
});
