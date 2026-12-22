package com.example.yenphone.data;

import com.example.yenphone.network.SyncPhoneDataPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

public class PhoneSavedData extends SavedData {
    private final Map<UUID, String> playerNumbers = new HashMap<>();
    private final Map<UUID, Long> bankBalances = new HashMap<>();
    private final Map<UUID, List<String>> contacts = new HashMap<>();
    private final Map<UUID, List<String>> smsInbox = new HashMap<>();
    private final Map<UUID, String> notes = new HashMap<>();
    private final List<String> forumPosts = new ArrayList<>();

    public static PhoneSavedData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(PhoneSavedData::load, PhoneSavedData::new, "yenphone_data");
    }

    public String getOrCreateNumber(UUID playerId) {
        return playerNumbers.computeIfAbsent(playerId, id -> {
            Random r = new Random();
            String num;
            do {
                num = String.format("+23 %03d %03d %02d %02d",
                        r.nextInt(1000), r.nextInt(1000), r.nextInt(100), r.nextInt(100));
            } while (playerNumbers.containsValue(num));
            bankBalances.putIfAbsent(id, 10000L);
            setDirty();
            return num;
        });
    }

    public UUID findPlayerByNumber(String number) {
        String clean = number.trim();
        for (Map.Entry<UUID, String> entry : playerNumbers.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(clean)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public long getBalance(UUID playerId) {
        getOrCreateNumber(playerId);
        return bankBalances.getOrDefault(playerId, 10000L);
    }

    public String transferYenByNumber(UUID fromId, String targetNumber, long amount) {
        if (amount <= 0) return "Сумма должна быть > 0";
        long bal = getBalance(fromId);
        if (bal < amount) return "Недостаточно средств!";
        UUID toId = findPlayerByNumber(targetNumber);
        if (toId == null) return "Номер не найден!";
        if (toId.equals(fromId)) return "Нельзя перевести себе!";
        bankBalances.put(fromId, bal - amount);
        bankBalances.put(toId, getBalance(toId) + amount);
        setDirty();
        return "Переведено " + amount + " ¥";
    }

    public void addContact(UUID ownerId, String entry) {
        contacts.computeIfAbsent(ownerId, k -> new ArrayList<>()).add(entry);
        setDirty();
    }

    public String sendSms(UUID fromId, String fromName, String targetNumber, String text) {
        UUID toId = findPlayerByNumber(targetNumber);
        if (toId == null) return "Номер не найден!";
        String fromNum = getOrCreateNumber(fromId);
        String msg = "[" + fromName + " (" + fromNum + ")]: " + text;
        smsInbox.computeIfAbsent(toId, k -> new ArrayList<>()).add(msg);
        smsInbox.computeIfAbsent(fromId, k -> new ArrayList<>()).add("[Вы -> " + targetNumber + "]: " + text);
        setDirty();
        return "СМС отправлено!";
    }

    public void addForumPost(String author, String text) {
        forumPosts.add("[" + author + "]: " + text);
        if (forumPosts.size() > 50) {
            forumPosts.remove(0);
        }
        setDirty();
    }

    public void setNote(UUID playerId, String text) {
        notes.put(playerId, text);
        setDirty();
    }

    public SyncPhoneDataPacket createSyncPacket(UUID playerId) {
        String myNum = getOrCreateNumber(playerId);
        long bal = getBalance(playerId);
        List<String> myContacts = new ArrayList<>(contacts.getOrDefault(playerId, Collections.emptyList()));
        List<String> mySms = new ArrayList<>(smsInbox.getOrDefault(playerId, Collections.emptyList()));
        List<String> posts = new ArrayList<>(forumPosts);
        String myNote = notes.getOrDefault(playerId, "");
        return new SyncPhoneDataPacket(myNum, bal, myContacts, mySms, posts, myNote, "");
    }

    public static PhoneSavedData load(CompoundTag tag) {
        PhoneSavedData data = new PhoneSavedData();
        CompoundTag nums = tag.getCompound("Numbers");
        for (String key : nums.getAllKeys()) {
            data.playerNumbers.put(UUID.fromString(key), nums.getString(key));
        }
        CompoundTag banks = tag.getCompound("Banks");
        for (String key : banks.getAllKeys()) {
            data.bankBalances.put(UUID.fromString(key), banks.getLong(key));
        }
        CompoundTag noteTag = tag.getCompound("Notes");
        for (String key : noteTag.getAllKeys()) {
            data.notes.put(UUID.fromString(key), noteTag.getString(key));
        }
        CompoundTag contactsTag = tag.getCompound("Contacts");
        for (String key : contactsTag.getAllKeys()) {
            ListTag list = contactsTag.getList(key, Tag.TAG_STRING);
            List<String> items = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) items.add(list.getString(i));
            data.contacts.put(UUID.fromString(key), items);
        }
        CompoundTag smsTag = tag.getCompound("Sms");
        for (String key : smsTag.getAllKeys()) {
            ListTag list = smsTag.getList(key, Tag.TAG_STRING);
            List<String> items = new ArrayList<>();
            for (int i = 0; i < list.size(); i++) items.add(list.getString(i));
            data.smsInbox.put(UUID.fromString(key), items);
        }
        ListTag posts = tag.getList("Forum", Tag.TAG_STRING);
        for (int i = 0; i < posts.size(); i++) {
            data.forumPosts.add(posts.getString(i));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag nums = new CompoundTag();
        playerNumbers.forEach((k, v) -> nums.putString(k.toString(), v));
        tag.put("Numbers", nums);

        CompoundTag banks = new CompoundTag();
        bankBalances.forEach((k, v) -> banks.putLong(k.toString(), v));
        tag.put("Banks", banks);

        CompoundTag noteTag = new CompoundTag();
        notes.forEach((k, v) -> noteTag.putString(k.toString(), v));
        tag.put("Notes", noteTag);

        CompoundTag contactsTag = new CompoundTag();
        contacts.forEach((k, list) -> {
            ListTag lt = new ListTag();
            list.forEach(s -> lt.add(StringTag.valueOf(s)));
            contactsTag.put(k.toString(), lt);
        });
        tag.put("Contacts", contactsTag);

        CompoundTag smsTag = new CompoundTag();
        smsInbox.forEach((k, list) -> {
            ListTag lt = new ListTag();
            list.forEach(s -> lt.add(StringTag.valueOf(s)));
            smsTag.put(k.toString(), lt);
        });
        tag.put("Sms", smsTag);

        ListTag posts = new ListTag();
        forumPosts.forEach(p -> posts.add(StringTag.valueOf(p)));
        tag.put("Forum", posts);
        return tag;
    }
}
