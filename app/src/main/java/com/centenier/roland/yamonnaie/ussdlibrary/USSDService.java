/*
 * Copyright (c) 2020. BoostTag E.I.R.L. Romell D.Z.
 * All rights reserved
 * porfile.romellfudi.com
 */

package com.centenier.roland.yamonnaie.ussdlibrary;

import android.accessibilityservice.AccessibilityService;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import com.centenier.roland.yamonnaie.AppController;

import java.util.ArrayList;
import java.util.List;

public class USSDService extends AccessibilityService {

    private final String ORANGE_SMS_PROOF_ONE = "SMS jusq";
    private final String ORANGE_SMS_PROOF_TWO = "Intra:";

    private final String MOOV_SMS_PROOF_ONE = "SMS tous reseaux val";
    private final String MOOV_SMS_PROOF_TWO = "disposez de";
    private static String TAG = USSDService.class.getSimpleName();

    private static AccessibilityEvent event;

    /**
     * Catch widget by Accessibility, when is showing at mobile display
     *
     * @param event AccessibilityEvent
     */
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        this.event = event;

        Log.d(TAG, "onAccessibilityEvent");

        String fullLog = String.format(
                "onAccessibilityEvent: [time] %s [text] %s",
                event.getEventTime(), event.getText());

        String full = event.getText().toString();
        if (full.contains(ORANGE_SMS_PROOF_ONE) && full.contains(ORANGE_SMS_PROOF_TWO)){
            try {
                String[] main = full.split(ORANGE_SMS_PROOF_ONE);
                String left = main[0];
                String[] sub = left.split(ORANGE_SMS_PROOF_TWO);
                String strSMS = sub[1];
                int smsLeft = Integer.parseInt(strSMS.trim());
                Log.v("USSDService", TAG + " getJsonFromSmsMessage strSMS: "+strSMS);
                Log.v("USSDService", TAG + " getJsonFromSmsMessage Orange smsLeft: "+smsLeft);
            }catch (Exception e){
                e.printStackTrace();
            }catch (Error er){
                er.printStackTrace();
            }
        }

        String fullMoov = event.getText().toString();
        if (fullMoov.contains(MOOV_SMS_PROOF_ONE) && fullMoov.contains(MOOV_SMS_PROOF_TWO)){
            try {
                String[] main = fullMoov.split(MOOV_SMS_PROOF_ONE);
                String left = main[0];
                String[] sub = left.split(MOOV_SMS_PROOF_TWO);
                String strSMS = sub[1];
                int smsLeft = Integer.parseInt(strSMS.trim());
                Log.v("USSDService", TAG + " getJsonFromSmsMessage strSMS: "+strSMS);
                Log.v("USSDService", TAG + " getJsonFromSmsMessage MOOV smsLeft: "+smsLeft);
            }catch (Exception e){
                e.printStackTrace();
            }catch (Error er){
                er.printStackTrace();
            }
        }


        if (USSDController.instance == null || !USSDController.instance.isRunning) {
            return;
        }

        if (LoginView(event) && notInputText(event)) {
            // first view or logView, do nothing, pass / FIRST MESSAGE
            clickOnButton(event, 0);
            USSDController.instance.isRunning = false;
            USSDController.instance.callbackInvoke.over(fullLog,event.getText().get(0).toString());
        } else if (problemView(event) || LoginView(event)) {
            // deal down
            clickOnButton(event, 1);
            USSDController.instance.callbackInvoke.over(fullLog,event.getText().get(0).toString());
        } else if (isUSSDWidget(event)) {
            // ready for work
            String response = event.getText().get(0).toString();
            if (response.contains("\n")) {
                response = response.substring(response.indexOf('\n') + 1);
            }
            if (notInputText(event)) {
                // not more input panels / LAST MESSAGE
                // sent 'OK' button
                clickOnButton(event, 0);
                USSDController.instance.isRunning = false;
                USSDController.instance.callbackInvoke.over(fullLog,response);
            } else {
                if (USSDController.instance.send)
                    USSDController.instance.callbackMessage.responseMessage(fullLog,response);
                else
                    USSDController.instance.callbackInvoke.responseInvoke(fullLog,response);
            }
        }

    }

    /**
     * Send whatever you want via USSD
     *
     * @param text any string
     */
    public static void send(String text) {
        setTextIntoField(event, text);
        clickOnButton(event, 1);
    }

    /**
     * Cancel USSD
     *
     */
    public static void cancel() {
        clickOnButton(event, 0);
    }

    /**
     * set text into input text at USSD widget
     *
     * @param event AccessibilityEvent
     * @param data  Any String
     */
    private static void setTextIntoField(AccessibilityEvent event, String data) {
        USSDController ussdController = USSDController.instance;
        Bundle arguments = new Bundle();
        arguments.putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, data);

        for (AccessibilityNodeInfo leaf : getLeaves(event)) {
            if (leaf.getClassName().equals("android.widget.EditText")
                    && !leaf.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)) {
                ClipboardManager clipboardManager = ((ClipboardManager) ussdController.context
                        .getSystemService(Context.CLIPBOARD_SERVICE));
                if (clipboardManager != null) {
                    clipboardManager.setPrimaryClip(ClipData.newPlainText("text", data));
                }

                leaf.performAction(AccessibilityNodeInfo.ACTION_PASTE);
            }
        }
    }

    /**
     * Method evaluate if USSD widget has input text
     *
     * @param event AccessibilityEvent
     * @return boolean has or not input text
     */
    protected static boolean notInputText(AccessibilityEvent event) {
        boolean flag = true;
        for (AccessibilityNodeInfo leaf : getLeaves(event)) {
            if (leaf.getClassName().equals("android.widget.EditText")) flag = false;
        }
        return flag;
    }

    /**
     * The AccessibilityEvent is instance of USSD Widget class
     *
     * @param event AccessibilityEvent
     * @return boolean AccessibilityEvent is USSD
     */
    private boolean isUSSDWidget(AccessibilityEvent event) {
        return (event.getClassName().equals("amigo.app.AmigoAlertDialog")
                || event.getClassName().equals("android.app.AlertDialog")
                || event.getClassName().equals("com.zte.mifavor.widget.AlertDialog"));
    }

    /**
     * The View has a login message into USSD Widget
     *
     * @param event AccessibilityEvent
     * @return boolean USSD Widget has login message
     */
    private boolean LoginView(AccessibilityEvent event) {
//        return isUSSDWidget(event)
//                && USSDController.instance.map.get(USSDController.KEY_LOGIN)
//                .contains(event.getText().get(0).toString());

        return false;
    }

    /**
     * The View has a problem message into USSD Widget
     *
     * @param event AccessibilityEvent
     * @return boolean USSD Widget has problem message
     */
    protected boolean problemView(AccessibilityEvent event) {
//        return isUSSDWidget(event)
//                && USSDController.instance.map.get(USSDController.KEY_ERROR)
//                .contains(event.getText().get(0).toString());
        return false;
    }

    /**
     * click a button using the index
     *
     * @param event AccessibilityEvent
     * @param index button's index
     */
    protected static void clickOnButton(AccessibilityEvent event, int index) {
        int count = -1;
        for (AccessibilityNodeInfo leaf : getLeaves(event)) {
            if (leaf.getClassName().toString().toLowerCase().contains("button")) {
                count++;
                if (count == index) {
                    leaf.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                }
            }
        }
    }

    private static List<AccessibilityNodeInfo> getLeaves(AccessibilityEvent event) {
        List<AccessibilityNodeInfo> leaves = new ArrayList<>();
        if (event.getSource() != null) {
            getLeaves(leaves, event.getSource());
        }

        return leaves;
    }

    private static void getLeaves(List<AccessibilityNodeInfo> leaves, AccessibilityNodeInfo node) {
        if (node.getChildCount() == 0) {
            leaves.add(node);
            return;
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            getLeaves(leaves, node.getChild(i));
        }
    }

    /**
     * Active when SO interrupt the application
     */
    @Override
    public void onInterrupt() {
        Log.d(TAG, "onInterrupt");
    }

    /**
     * Configure accessibility server from Android Operative System
     */
    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "onServiceConnected");
        AppController.alreadyOn = true;

    }

    @Override
    public boolean onUnbind(Intent intent) {
        // Case On Destroy
        Log.d(TAG, "onUnbind");
        AppController.alreadyOn = false;
        return super.onUnbind(intent);
    }
}