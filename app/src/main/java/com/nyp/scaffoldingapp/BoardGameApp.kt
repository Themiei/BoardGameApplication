package com.nyp.scaffoldingapp

import android.app.Application
import com.nyp.scaffoldingapp.UserApi.loadCollectionData
import com.nyp.scaffoldingapp.data.AccountRepository
import com.nyp.scaffoldingapp.data.CollectionRepository


class BoardGameApp : Application() {
    val collectionRepository = CollectionRepository(UserApi::loadCollectionData)
    val accountRepository = AccountRepository(UserApi::loadAccounts)
}