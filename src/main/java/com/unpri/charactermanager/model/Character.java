package com.unpri.charactermanager.model;

public class Character {
    public static final int MIN_NAME_LENGTH = 3;
    public static final int MAX_NAME_LENGTH = 20;
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 99;
    public static final int MAX_MAGE_LEVEL = 60;

    private final String name;
    private final CharacterType type;
    private final int level;
    private final int hitPoints;
    private final int attackPower;

    public Character(String name, CharacterType type, int level) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        String trimmedName = name.trim();
        if (trimmedName.length() < MIN_NAME_LENGTH || trimmedName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "Nama harus " + MIN_NAME_LENGTH + "-" + MAX_NAME_LENGTH + " karakter");
        }
        if (!trimmedName.matches("[A-Za-z ]+")) {
            throw new IllegalArgumentException("Nama hanya boleh berisi huruf dan spasi");
        }
        if (type == null) {
            throw new IllegalArgumentException("Role wajib dipilih");
        }
        if (level < MIN_LEVEL || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Level harus " + MIN_LEVEL + "-" + MAX_LEVEL);
        }
        if (type == CharacterType.MAGE && level > MAX_MAGE_LEVEL) {
            throw new IllegalArgumentException("Role MAGE maksimal level " + MAX_MAGE_LEVEL);
        }

        this.name = trimmedName;
        this.type = type;
        this.level = level;
        this.hitPoints = 50 + (level * 10);
        this.attackPower = 10 + (level * 3);
    }

    public String getName() {
        return name;
    }

    public CharacterType getType() {
        return type;
    }

    public int getLevel() {
        return level;
    }

    public int getHitPoints() {
        return hitPoints;
    }

    public int getAttackPower() {
        return attackPower;
    }
}