package com.centenier.roland.yamonnaie.receiver

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.centenier.roland.yamonnaie.presenters.PostProvisioningHelper

class ProvisioningSuccessActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val helper = PostProvisioningHelper(this)
        helper.completeProvisioning()
        finish()
    }
}