package com.nyp.scaffoldingapp

import android.app.Application
import com.nyp.scaffoldingapp.UserApi.fetchData
import com.nyp.scaffoldingapp.data.CollectionRepository
import com.nyp.scaffoldingapp.data.model.collections.CollectionData

class BoardGameApp : Application() {
    val collectionRepository = CollectionRepository(fetchData<>)
}