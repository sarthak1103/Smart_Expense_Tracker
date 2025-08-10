package com.smartexpensetracker

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for the Smart Expense Tracker.
 * Initializes Hilt dependency injection.
 */
@HiltAndroidApp
class ExpenseTrackerApplication : Application()
