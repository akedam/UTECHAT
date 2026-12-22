package com.example.utechat.feature.main.ui;

import android.os.Bundle;
import com.example.utechat.feature.moments.MomentsFragment;
import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.utechat.R;
import com.example.utechat.core.common.AuthGate;
import com.example.utechat.core.common.Constants;
import com.example.utechat.feature.notifications.NotificationPreferences;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.widget.Toast;
import com.example.utechat.feature.conversations.ui.ConversationsFragment;
import com.example.utechat.feature.friends.ui.FriendsFragment;
import com.example.utechat.feature.profile.ui.ProfileFragment;
import com.example.utechat.feature.discover.ui.DiscoverFragment;

/**
 * Activity chứa Bottom Navigation và 3 Fragment chính:
 * - Tab 0: Hội thoại (ConversationsFragment)
 * - Tab 1: Bạn bè (FriendsFragment)
 * - Tab 2: Hồ sơ (ProfileFragment)
 *
 * MainActivity không chứa logic nghiệp vụ — chỉ điều phối Fragment.
 */
public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_OPEN_COMMUNITY = "open_community";
    public static final String EXTRA_GROUP_WITH = "group_with_friend";
    public static final String EXTRA_MANAGE_GROUP = "manage_group";

    private final ActivityResultLauncher<String> notificationPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) Toast.makeText(this, R.string.notifications_permission_denied, Toast.LENGTH_LONG).show();
            });

    private LinearLayout bottomNav;
    private int selectedTabId = R.id.nav_conversations;

    // Giữ instance fragment để không tạo lại khi switch tab
    private ConversationsFragment conversationsFragment;
    private FriendsFragment friendsFragment;
    private ProfileFragment profileFragment;
    private DiscoverFragment discoverFragment;
    private MomentsFragment momentsFragment;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (AuthGate.redirectIfSignedOut(this)) return;
        setContentView(R.layout.activity_main);
        View content = findViewById(android.R.id.content);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars()
                            | androidx.core.view.WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            boolean tin = selectedTabId == R.id.nav_moments;
            android.graphics.drawable.Drawable top = tin
                    ? new android.graphics.drawable.ColorDrawable(getColor(R.color.chat_canvas))
                    : androidx.appcompat.content.res.AppCompatResources.getDrawable(this, R.drawable.bg_header_gradient);
            android.graphics.drawable.LayerDrawable background = new android.graphics.drawable.LayerDrawable(
                    new android.graphics.drawable.Drawable[]{
                            top,
                            new android.graphics.drawable.ColorDrawable(androidx.core.content.ContextCompat.getColor(this, R.color.utechat_surface))});
            background.setLayerGravity(1, android.view.Gravity.BOTTOM);
            background.setLayerHeight(1, bars.bottom);
            view.setBackground(background);
            androidx.core.view.WindowCompat.getInsetsController(getWindow(), view).setAppearanceLightStatusBars(tin);
            return insets;
        });
        androidx.core.view.WindowCompat.getInsetsController(getWindow(), content).setAppearanceLightStatusBars(false);
        androidx.core.view.WindowCompat.getInsetsController(getWindow(), content).setAppearanceLightNavigationBars(
                (getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                        != android.content.res.Configuration.UI_MODE_NIGHT_YES);

        bottomNav = findViewById(R.id.bottom_nav);
        setupFragments();
        setupBottomNav();
        openCommunityIfRequested(getIntent());
        if (savedInstanceState == null) openNotificationConversation(getIntent());
        if (savedInstanceState == null) openMoment(getIntent());
        explainAndRequestNotifications();
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        openNotificationConversation(intent);
        openMoment(intent);
        openCommunityIfRequested(intent);
    }

    private void openCommunityIfRequested(Intent intent) {
        if (intent != null && intent.getBooleanExtra(EXTRA_OPEN_COMMUNITY, false)) {
            String friendUid = intent.getStringExtra(EXTRA_GROUP_WITH);
            String groupId = intent.getStringExtra(EXTRA_MANAGE_GROUP);
            intent.removeExtra(EXTRA_OPEN_COMMUNITY);
            intent.removeExtra(EXTRA_GROUP_WITH);
            intent.removeExtra(EXTRA_MANAGE_GROUP);
            showTab(R.id.nav_discover);
            discoverFragment.prepareGroupWith(friendUid);
            if (groupId != null) discoverFragment.openGroupMembers(groupId);
        }
    }

    private void openMoment(Intent intent) {
        if (intent == null || !intent.hasExtra(MomentsFragment.EXTRA_ID)) return;
        String id = intent.getStringExtra(MomentsFragment.EXTRA_ID);
        intent.removeExtra(MomentsFragment.EXTRA_ID);
        showTab(R.id.nav_moments);
        momentsFragment.openTarget(id);
    }

    private void openNotificationConversation(Intent intent) {
        if (intent == null || !intent.hasExtra(Constants.EXTRA_CONVERSATION_ID)) return;
        String conversationId = intent.getStringExtra(Constants.EXTRA_CONVERSATION_ID);
        if (conversationId == null || conversationId.trim().isEmpty()) return;
        Intent chat = new Intent(this, com.example.utechat.feature.chat.ui.ChatActivity.class);
        chat.putExtra(Constants.EXTRA_CONVERSATION_ID, conversationId);
        chat.putExtra(Constants.EXTRA_CONVERSATION_TITLE, intent.getStringExtra(Constants.EXTRA_CONVERSATION_TITLE));
        chat.putExtra(Constants.EXTRA_CONVERSATION_TYPE, intent.getStringExtra(Constants.EXTRA_CONVERSATION_TYPE));
        intent.removeExtra(Constants.EXTRA_CONVERSATION_ID);
        intent.removeExtra(Constants.EXTRA_CONVERSATION_TITLE);
        intent.removeExtra(Constants.EXTRA_CONVERSATION_TYPE);
        startActivity(chat);
    }

    private void explainAndRequestNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                || NotificationPreferences.wasPermissionPrompted(this)) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.notifications_permission_title)
                .setMessage(R.string.notifications_permission_message)
                .setPositiveButton(R.string.notifications_permission_allow, (dialog, which) -> {
                    NotificationPreferences.setPermissionPrompted(this);
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS);
                })
                .setNegativeButton(R.string.notifications_permission_skip, (dialog, which) ->
                        NotificationPreferences.setPermissionPrompted(this))
                .show();
    }

    private void setupFragments() {
        FragmentManager manager = getSupportFragmentManager();
        conversationsFragment = findOrCreate(manager, "conversations", ConversationsFragment.class);
        friendsFragment = findOrCreate(manager, "friends", FriendsFragment.class);
        profileFragment = findOrCreate(manager, "profile", ProfileFragment.class);
        discoverFragment = findOrCreate(manager, "discover", DiscoverFragment.class);
        momentsFragment = findOrCreate(manager, "moments", MomentsFragment.class);

        for (Fragment fragment : new Fragment[]{conversationsFragment, friendsFragment, profileFragment, discoverFragment, momentsFragment}) {
            if (fragment.isAdded() && !fragment.isHidden()) { activeFragment = fragment; break; }
        }
        if (activeFragment == null) activeFragment = conversationsFragment;

        androidx.fragment.app.FragmentTransaction transaction = manager.beginTransaction();
        addIfNeeded(transaction, conversationsFragment, "conversations");
        addIfNeeded(transaction, friendsFragment, "friends");
        addIfNeeded(transaction, profileFragment, "profile");
        addIfNeeded(transaction, discoverFragment, "discover");
        addIfNeeded(transaction, momentsFragment, "moments");
        transaction.commitNow();
        if (!activeFragment.isVisible()) manager.beginTransaction().show(activeFragment).commitNow();
    }

    private <T extends Fragment> T findOrCreate(FragmentManager manager, String tag, Class<T> type) {
        Fragment restored = manager.findFragmentByTag(tag);
        if (type.isInstance(restored)) return type.cast(restored);
        try { return type.getDeclaredConstructor().newInstance(); }
        catch (ReflectiveOperationException impossible) { throw new IllegalStateException(impossible); }
    }

    private void addIfNeeded(androidx.fragment.app.FragmentTransaction transaction, Fragment fragment, String tag) {
        if (!fragment.isAdded()) transaction.add(R.id.fragment_container, fragment, tag);
        if (fragment != activeFragment) transaction.hide(fragment);
    }

    private void setupBottomNav() {
        int[] tabIds = {R.id.nav_conversations, R.id.nav_friends, R.id.nav_moments, R.id.nav_discover, R.id.nav_profile};
        for (int tabId : tabIds) {
            View tab = bottomNav.findViewById(tabId);
            tab.setOnClickListener(view -> showTab(tabId));
        }
        int selected = activeFragment == friendsFragment ? R.id.nav_friends
                : activeFragment == momentsFragment ? R.id.nav_moments
                : activeFragment == profileFragment ? R.id.nav_profile
                : activeFragment == discoverFragment ? R.id.nav_discover : R.id.nav_conversations;
        showTab(selected);
    }

    private void showTab(int tabId) {
        Fragment target = tabId == R.id.nav_friends ? friendsFragment
                : tabId == R.id.nav_moments ? momentsFragment
                : tabId == R.id.nav_discover ? discoverFragment
                : tabId == R.id.nav_profile ? profileFragment : conversationsFragment;
        if (activeFragment != target) {
            getSupportFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commit();
            activeFragment = target;
        }
        selectedTabId = tabId;
        androidx.core.view.ViewCompat.requestApplyInsets(findViewById(android.R.id.content));
        int[] tabIds = {R.id.nav_conversations, R.id.nav_friends, R.id.nav_moments, R.id.nav_discover, R.id.nav_profile};
        for (int id : tabIds) bottomNav.findViewById(id).setSelected(id == tabId);
    }

    public void openFriends() { showTab(R.id.nav_friends); }
    public void openProfile() { showTab(R.id.nav_profile); }
    public void openMomentHistory() {
        showTab(R.id.nav_moments);
        momentsFragment.openHistory();
    }

    @Override
    public void onBackPressed() {
        if (selectedTabId == R.id.nav_moments && momentsFragment.handleBack()) return;
        if (selectedTabId != R.id.nav_conversations) {
            showTab(R.id.nav_conversations);
        } else {
            super.onBackPressed();
        }
    }
}
