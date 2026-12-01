package com.nyp.scaffoldingapp

import android.app.Application
import com.nyp.scaffoldingapp.data.CollectionRepository
import com.nyp.scaffoldingapp.data.model.collections.CollectionData

class BoardGameApp : Application() {
    //temporary till json reader is fixed
    val collectionRepository = CollectionRepository(loader = { CollectionData() })
}