package com.example.yenphone.client;

import com.example.yenphone.network.SyncPhoneDataPacket;

import java.util.ArrayList;
import java.util.List;

public class ClientPhoneCache {
    public static String myNumber = "+23 000 000 00 00";
    public static long balance = 0;
    public static List<String> contacts = new ArrayList<>();
    public static List<String> sms = new ArrayList<>();
    public static List<String> forumPosts = new ArrayList<>();
    public static String note = "";
    public static String statusMessage = "";

    public static void update(SyncPhoneDataPacket pkt) {
        myNumber = pkt.myNumber;
        balance = pkt.balance;
        contacts = pkt.contacts;
        sms = pkt.sms;
        forumPosts = pkt.forumPosts;
        note = pkt.note;
        statusMessage = pkt.statusMessage;
    }
}
