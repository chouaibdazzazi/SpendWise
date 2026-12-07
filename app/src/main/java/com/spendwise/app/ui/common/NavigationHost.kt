package com.spendwise.app.ui.common

import androidx.annotation.IdRes

interface NavigationHost {
    fun navigateTo(@IdRes menuItemId: Int)
}
