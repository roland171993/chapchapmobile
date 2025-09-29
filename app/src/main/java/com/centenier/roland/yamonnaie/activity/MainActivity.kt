package com.centenier.roland.yamonnaie.activity

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.RequiresApi
import com.centenier.roland.yamonnaie.AppController
import com.centenier.roland.yamonnaie.R
import com.centenier.roland.yamonnaie.enums.ComTag
import com.centenier.roland.yamonnaie.enums.Operators
import com.centenier.roland.yamonnaie.model.MessageEB
import com.centenier.roland.yamonnaie.presenters.BaseActivity
import com.centenier.roland.yamonnaie.presenters.ConfigManager
import com.centenier.roland.yamonnaie.presenters.RequestSender
import com.centenier.roland.yamonnaie.receiver.DeviceAdminSampleReceiver
import com.centenier.roland.yamonnaie.service.BootNetworkSchedulerService
import com.centenier.roland.yamonnaie.utils.Constants
import com.centenier.roland.yamonnaie.utils.Save
import com.centenier.roland.yamonnaie.utils.Utils
import kotlinx.android.synthetic.main.activity_main.*
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import java.util.*


class MainActivity : BaseActivity() {
    private val TAG = javaClass.simpleName
    var alarmPlayer: MediaPlayer? = null
    lateinit var configManager:ConfigManager
    private lateinit var dpm: DevicePolicyManager
    private lateinit var receiverCompoName:ComponentName
    private val REQUEST_PROVISION_MANAGED_PROFILE = 1
    val REQUEST_CODE_ENABLE_ADMIN = 778
    companion object{
        var activity: MainActivity? = null
    }

    override fun myView(): Int {
        return R.layout.activity_main
    }

    override fun activityCreated(savedInstanceState: Bundle?) {
        activity = this
//        val b = BootConnectivityReceiver()
//        b.sendEvent(this)
        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        receiverCompoName = DeviceAdminSampleReceiver.getComponentName(this)

        configManager = ConfigManager(this)

        toLog("activityCreated started ")
        toLog("activityCreated PACKAGE NAME $packageName ")
        if (!pUtil!!.isAllPermissionsGranded()){
            toLog("activityCreated No Permission Granted ")
            return
        }else{
            setupApp()
        }
    }

    private fun setupApp() {
        val filter = IntentFilter(Intent.ACTION_MAIN)
        filter.addCategory(Intent.CATEGORY_HOME)
        filter.addCategory(Intent.CATEGORY_DEFAULT)

        if (!dpm.isAdminActive(receiverCompoName)){
            showMessage("activityCreated Admin Not Granted ")
            enableAdmin()
            return
        }else{
            if(!dpm.isProfileOwnerApp(packageName)){
                toLog("WARNING App not full Admin DONT OWN PROFIL")
            }else{
                val activityComponent = ComponentName(
                    applicationContext,
                    MainActivity::class.java
                )
                dpm.addPersistentPreferredActivity(receiverCompoName,filter,activityComponent)
                pUtil!!.autoGrantPermissions(dpm,receiverCompoName,packageName)
                if (!AppController.alreadyOn){
                    toLog("USSD AccesibilityAccess NOT GRANTED so request Grant")
                    var mList = ArrayList<String>()
                    mList.add(packageName)
                    dpm.setPermittedAccessibilityServices(receiverCompoName,mList)
                }
            }

            toLog("Admin app Granted")
            scheduleJob()
            setAppAsDefaultMessenger()
            // updateUI()

            updateConfigBtn.setOnClickListener {
                configManager.scanQRCode(this) { error ->
                    error?.let {
                        showMessage(it)
                    }
                }
            }
            demoBtn.setOnClickListener {
                doTest()
            }
            resumeBuySMSBtn.setOnClickListener {
                allowBuySMS()
            }
            buySMSBtn.setOnClickListener {
                buyAndReadSMSCount()
            }
            resumeTransfertBtn.setOnClickListener {
                transfertDecodeFailedLinear.visibility = View.GONE
                it.visibility                          = View.GONE
                Save.defaultSaveString(Constants.PREF_OPERATOR_DECODE_FAILED,"",this)
                val signal = MessageEB()
                signal.classSender = this.javaClass.simpleName
                signal.tag         = ComTag.CLIENT_STOP_ALARM
                signal.alarmId     = R.raw.alarm_danger
                sendSignal(signal)
                toLog("--> DANGER Someone Press Continu AFTER ONE TRANSFERT HAS FAILED AND NEED MANUAL VALIDATION CAUSE OPERATOR HAS UPDATE OR CHANGE HIS MESSAGE <-- ")
            }
        }
    }

    private fun allowBuySMS() {
        if (resumeBuySMSBtn.visibility != View.GONE){
            resumeBuySMSBtn.visibility = View.GONE
        }
        Save.defaultSaveString(Constants.PREF_BUY_SMS_ERROR,"",this)
        val signal = MessageEB()
        signal.classSender = this.javaClass.simpleName
        signal.tag         = ComTag.CLIENT_STOP_ALARM
        signal.alarmId     = R.raw.alarm_danger
        sendSignal(signal)
        toLog("--> DANGER Someone Press Continu AFTER ONE BUY SMS HAS FAILED AND NEED MANUAL VALIDATION CAUSE OPERATOR HAS UPDATE OR CHANGE HIS MESSAGE <-- ")
    }

    fun showBuySmsInfo(tracability:String){
        // Server Will be notify By POST when Read SMS
        runOnUiThread {
            val msg = "${getString(R.string.buy_sms_succes)}$tracability"
            buySMSResultTView.text  = msg
            Utils.showToast(this,msg)
        }

    }

    private fun buyAndReadSMSCount() {
        val sender = RequestSender()
        sender.doMTNBuySMS(this,{
            showFailedBuySMSDetail()
        },{tracability->
            showBuySmsInfo(tracability)
        })
    }

    override fun onPermissionGrantedNow() {
        setupApp()
    }

    override fun onEventMsg(mMsg: MessageEB) {
        val  app = AppController.instance
        if (Utils.isNull(app)){
            toLog("onEventMsg app is Nulll")
            return
        }else{
            app!!.removeLastSignal()
        }

        when(mMsg.tag){
            ComTag.CLIENT_BUY_SMS_SUCCES ->{
                if (!mMsg.isValid(null,true)){
                    toLog("SIGNAL CLIENT_BUY_SMS_SUCCES but msg is not valid")
                    return
                }else{
                    showBuySmsInfo(mMsg.msg!!)
                }
                return
            }
            ComTag.CLIENT_BUY_SMS_FAILED ->{
                if (!mMsg.isValid(true,null)){
                    toLog("SIGNAL CLIENT_BUY_SMS_FAILED but msg is not valid")
                    return
                }else{
                    showFailedBuySMSDetail()
                }
                return
            }
            ComTag.CLIENT_OPERATOR_DECODE_MSG_FAILED ->{
                if (!mMsg.isValid(true,null)){
                    toLog("SIGNAL CLIENT_OPERATOR_DECODE_MSG_FAILED but msg is not valid")
                    return
                }else{
                    showFailedTransactionDetail(false)
                }
            }
            else ->{
                toLog("SIGNAL onEvent Not Implemented${mMsg.tag!!.name}")
            }
        }
    }

    private fun showFailedBuySMSDetail() {
        val tracability = Save.defaultLoadString(Constants.PREF_BUY_SMS_ERROR,this)
        if (Utils.isNullOrEmpty(tracability)){
            return
        }else{
            val msg = "${getString(R.string.buy_sms_failed)}$tracability"
            runOnUiThread {
                if (buySMSResultTView.visibility != View.VISIBLE){
                    buySMSResultTView.visibility = View.VISIBLE
                }
                buySMSResultTView.text  = msg
                Utils.showToast(this,msg)
            }

        }
    }

    fun showFailedTransactionDetail(sendCaseAfterRestart:Boolean){
        val body = Save.defaultLoadString(Constants.PREF_OPERATOR_DECODE_FAILED,this)
        if (Utils.isNullOrEmpty(body)){
            toLog("showTransactionDecodeFailedDetail NO DETAIL FOUND shared is Empty or Null")
            return
        }else{
            runOnUiThread {
                transfertDecodeFailedLinear.visibility = View.VISIBLE
                resumeTransfertBtn.visibility          = View.VISIBLE
                val json = JSONObject(body!!)
                val idToSendJob:Long                    = json.getLong(Constants.JSON_KEY_ID_TO_SEND_JOB)
                val moneyBeforeSendTransaction: Int     = json.getInt(Constants.JSON_KEY_MONEY_BEFORE_TRANSACTION)
                val moneyToTransfert:Int                = json.getInt(Constants.JSON_KEY_MONEY_TO_TRANSFERT)
                var personPhone:String?                 = json.getString(Constants.JSON_KEY_PERSON_PHONE)
                if (Utils.isNullOrEmpty(personPhone)){
                    personPhone = ""
                }
                val moneyBeforeSend = moneyBeforeSendTransaction.toString() + getString(R.string.money_device)
                val moneyCaseSucces = Utils.clone(moneyBeforeSendTransaction) - Utils.clone(moneyToTransfert)
                val moneySuccesStr = moneyCaseSucces.toString() + getString(R.string.money_device)

                var explanationMsg = getString(R.string.money_explanation)
                explanationMsg += " idToSendJob: ${Utils.clone(idToSendJob)} "+" personPhone:${Utils.clone(personPhone!!)}"+ " moneyToTransfert:${Utils.clone(moneyToTransfert)}"

                moneyBeforeSendTransactionTV.text = moneyBeforeSend
                caseNoEnoughTV.text               = Utils.clone(moneyBeforeSend) // Money Not Enough So Nothing removed by operator
                caseFailedTV.text                 = Utils.clone(moneyBeforeSend) // Transaction Failed So Nothing removed by operator
                caseSuccesTV.text                 = moneySuccesStr
                moneyExplanationTV.text           = explanationMsg
                moneyExplanationTV.setTextColor(Color.RED)
            }

            if (sendCaseAfterRestart){
                val signal = MessageEB()
                signal.classSender = this.javaClass.simpleName
                signal.tag         = ComTag.CLIENT_OPERATOR_DECODE_MSG_FAILED
                signal.alarmId     = R.raw.alarm_danger
                sendSignal(signal)
            }
        }
    }

    private fun setupProfil() {
//        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
//
//        intent.putExtra(
//            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
//            receiverCompoName
//        )
//
//        if (intent.resolveActivity(activity!!.packageManager) != null) {
//            startActivityForResult(intent, REQUEST_PROVISION_MANAGED_PROFILE)
//            activity!!.finish()
//        } else {
//            Toast.makeText(
//                activity, "Device provisioning is not enabled. Stopping.",
//                Toast.LENGTH_SHORT
//            ).show()
//        }
    }

    private fun doTest() {
        toLog(" doTest fired")
        val sender = RequestSender()
        sender.testBuySMSMTN(this)
    }


    private fun showMessage(msg: String) {
        toLog(Utils.clone(msg))
        Utils.showToast(this,msg)
    }

    private fun setAppAsDefaultMessenger() {
        pUtil?.let {
            if (it.isAllPermissionsGranded()){
                if (!com.centenier.roland.yamonnaie.sms.util.Utils.isDefaultSmsApp(this)) {
                    com.centenier.roland.yamonnaie.sms.util.Utils.setDefaultSmsApp(this)
                }
            }
        }

    }

    override val sonActivity: Activity
        get() = this
    override val toastLayout: View?
        get() = TODO("Not yet implemented")

    override fun toLog(s: String) {
        Utils.toLog("$TAG  $s")
    }

    override fun onRestart() {
        super.onRestart()
        setAppAsDefaultMessenger()

    }

    override fun onResume() {
        super.onResume()
        showFailedTransactionDetail(true)
        showSMSPanel()
    }

    private fun showSMSPanel() {
        if (!ConfigManager.isValid()){
            return
        }else{
            if (ConfigManager.currentOperator != Operators.MTN){
                return
            }else{
                // Case MTN
                if (ConfigManager.isRetraitPhone){
                    // CASE Transfert Phone
                    return
                }else{
                    // Show Panel
                    if (manageSMSLinear.visibility != View.VISIBLE){
                        manageSMSLinear.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == REQUEST_PROVISION_MANAGED_PROFILE) {
            if (resultCode == Activity.RESULT_OK) {
                showMessage("Provisioning done.")
            } else {
                showMessage("Provisioning failed.")
            }
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
        configManager.onActivityResult(requestCode, resultCode, data,this,{ err->
            err?.let {
                runOnUiThread {
                    showMessage(err)
                }
            }
        },{
            stopAlarm()
            updateUI()
        })
    }

    private fun stopAlarm() {

    }

    private fun updateUI() {
        runOnUiThread {
            toLog("updateUI Start")
            if (Utils.isNull(configManager)){
                toLog("updateUI configManager is Null ")
            }else{
                configManager.getConfigServer(callbackError = {error ->
                    error?.let {
                        playAlarm(R.raw.alarm_server_disconnected)
                        showMessage(it)
                    }
                    configManager.caseFirstTime(this) { errorFirst ->
                        errorFirst?.let {
                            runOnUiThread {
                                showMessage(it)
                            }

                        }
                    }
                },callbackSucces = { serverPort: Int, serverIP: String, _: String ->
                    toLog("getConfigServer Succes ")
                    portTextView.text = (getString(R.string.server_port)+" "+ serverPort.toString())
                    ipTextView.text = (getString(R.string.server_ip)+" "+ serverIP)
                })
            }
        }

    }

    private fun playAlarm(alarmServerDisconnected: Int) {
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private fun scheduleJob() {
        val myJob = JobInfo.Builder(
            0, ComponentName(
                this,
                BootNetworkSchedulerService::class.java
            )
        )
            .setRequiresCharging(false)
            .setMinimumLatency(1000)
            .setOverrideDeadline(3000)
            .setPersisted(true)
            .build()
        val jobScheduler = getSystemService(JOB_SCHEDULER_SERVICE) as JobScheduler
        jobScheduler.schedule(myJob)
    }


    override fun onStop() {
        // A service can be "started" and/or "bound". In this case, it's "started" by this Activity
        // and "bound" to the JobScheduler (also called "Scheduled" by the JobScheduler). This call
        // to stopService() won't prevent scheduled jobs to be processed. However, failing
        // to call stopService() would keep it alive indefinitely.
        // Listen DbUnitwork change
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            stopService(Intent(this, BootNetworkSchedulerService::class.java))
        }
        super.onStop()
    }

    override fun onStart() {
        super.onStart()
        // Start service and provide it a way to communicate with this class.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            val startServiceIntent = Intent(this, BootNetworkSchedulerService::class.java)
            startService(startServiceIntent)
        }
    }


    fun enableAdmin(){
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
        intent.putExtra(
            DevicePolicyManager.EXTRA_DEVICE_ADMIN,
            DeviceAdminSampleReceiver.getComponentName(this)
        )
        intent.putExtra(
            DevicePolicyManager.EXTRA_ADD_EXPLANATION,
            getString(R.string.admin_explanation))
        startActivity(intent)
    }

    override fun sendSignal(msg: MessageEB) {
        if (!msg.isValid(null,null)){
            toLog("sendSignal msg not valid")
            return
        }else{
            try {
                EventBus.getDefault().post(msg)
                // Enable Realtime
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}