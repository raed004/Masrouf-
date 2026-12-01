package com.example.masrouf;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The "data contract" shared by the 4 screens (written together by the team).
 * Everything is saved with SharedPreferences, so the data is still there
 * when the application is closed and opened again.
 */
public final class BudgetStore {

    /** Expense categories. The order is the same everywhere (radio buttons, summary table). */
    public static final String[] CATEGORIES = {"food", "transport", "cafe", "phone", "studies", "leisure"};

    /** Short label of each category, same order as CATEGORIES. */
    public static final int[] CATEGORY_LABELS = {
            R.string.cat_short_food, R.string.cat_short_transport, R.string.cat_short_cafe,
            R.string.cat_short_phone, R.string.cat_short_studies, R.string.cat_short_leisure
    };

    private static final String PREFS_NAME = "masrouf";
    private static final String KEY_NAME = "name";
    private static final String KEY_ALLOWANCE = "allowance";
    private static final String KEY_GOAL = "goal";
    private static final String KEY_COUNT = "count";
    private static final String PREFIX_CATEGORY = "category_";

    private final SharedPreferences prefs;

    public BudgetStore(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- profile (screen 1)

    public boolean hasProfile() {
        return prefs.contains(KEY_NAME);
    }

    public String getName() {
        return prefs.getString(KEY_NAME, "");
    }

    /** Monthly budget, in millimes. */
    public long getAllowance() {
        return prefs.getLong(KEY_ALLOWANCE, 0);
    }

    public void saveProfile(String name, long allowanceMillimes) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putLong(KEY_ALLOWANCE, allowanceMillimes)
                .apply();
    }

    // ---------------------------------------------------------------- expenses (screens 2 and 3)

    public void addExpense(String category, long amountMillimes) {
        prefs.edit()
                .putLong(PREFIX_CATEGORY + category, getCategoryTotal(category) + amountMillimes)
                .putInt(KEY_COUNT, getExpenseCount() + 1)
                .apply();
    }

    public long getCategoryTotal(String category) {
        return prefs.getLong(PREFIX_CATEGORY + category, 0);
    }

    public int getExpenseCount() {
        return prefs.getInt(KEY_COUNT, 0);
    }

    public long getTotalSpent() {
        long total = 0;
        for (String category : CATEGORIES) {
            total += getCategoryTotal(category);
        }
        return total;
    }

    /** Budget minus expenses (negative when the budget is exceeded). */
    public long getRemaining() {
        return getAllowance() - getTotalSpent();
    }

    /** Deletes the expenses of the month; name, budget and goal are kept. */
    public void resetMonth() {
        SharedPreferences.Editor editor = prefs.edit();
        for (String category : CATEGORIES) {
            editor.remove(PREFIX_CATEGORY + category);
        }
        editor.remove(KEY_COUNT).apply();
    }

    // ---------------------------------------------------------------- savings goal (screen 4)

    public boolean hasGoal() {
        return prefs.contains(KEY_GOAL);
    }

    public long getGoal() {
        return prefs.getLong(KEY_GOAL, 0);
    }

    public void setGoal(long goalMillimes) {
        prefs.edit().putLong(KEY_GOAL, goalMillimes).apply();
    }
}
