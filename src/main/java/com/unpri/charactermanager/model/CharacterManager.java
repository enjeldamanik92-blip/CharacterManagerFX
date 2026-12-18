package com.unpri.charactermanager.model;

import java.util.ArrayList;

public class CharacterManager {

    public static final int MAX_CHARACTERS = 20;
    public static final int MAX_NAME_LENGTH = Character.MAX_NAME_LENGTH;
    private final ArrayList<Character> characterList;

    public CharacterManager() {
        characterList = new ArrayList<>();
    }

    public boolean isFull() {
        return characterList.size() >= MAX_CHARACTERS;
    }

    public boolean isEmpty() {
        return characterList.isEmpty();
    }

    public int getRemainingCapacity() {
        return Math.max(0, MAX_CHARACTERS - characterList.size());
    }

    public void addCharacter(Character character) {
        if (character == null) {
            throw new IllegalArgumentException("Karakter tidak boleh null");
        }
        if (isFull()) {
            throw new IllegalArgumentException("Kapasitas maksimal " + MAX_CHARACTERS + " karakter tercapai");
        }
        if (isNameTaken(character.getName())) {
            throw new IllegalArgumentException("Nama sudah dipakai");
        }

        characterList.add(character);
    }

    /** Mengembalikan true jika sudah ada karakter bernama sama (tanpa membedakan huruf besar/kecil). */
    public boolean isNameTaken(String name) {
        if (name == null) {
            return false;
        }
        String target = name.trim();
        for (Character c : characterList) {
            if (c.getName() != null && c.getName().equalsIgnoreCase(target)) {
                return true;
            }
        }
        return false;
    }

    public Character findByName(String name) {
        if (name == null) {
            return null;
        }
        String target = name.trim();
        for (Character c : characterList) {
            if (c.getName() != null && c.getName().equalsIgnoreCase(target)) {
                return c;
            }
        }
        return null;
    }

    public boolean removeCharacter(String name) {
        Character target = findByName(name);
        if (target != null) {
            return characterList.remove(target);
        }
        return false;
    }

    public void clearAll() {
        characterList.clear();
    }

    public int getTotalCharacters() {
        return characterList.size();
    }

    public ArrayList<Character> getAllCharacters() {
        return new ArrayList<>(characterList);
    }

    public double getAverageLevel() {
        if (characterList.isEmpty()) {
            return 0.0;
        }
        int totalLevel = 0;
        for (Character c : characterList) {
            totalLevel += c.getLevel();
        }
        return (double) totalLevel / characterList.size();
    }

    public ArrayList<Character> findByType(CharacterType type) {
        ArrayList<Character> result = new ArrayList<>();
        if (type == null) {
            return result;
        }
        for (Character c : characterList) {
            if (c.getType() == type) {
                result.add(c);
            }
        }
        return result;
    }

    public Character findStrongest() {
        if (characterList.isEmpty()) {
            return null;
        }
        Character strongest = characterList.get(0);
        for (Character c : characterList) {
            if (c.getAttackPower() > strongest.getAttackPower()) {
                strongest = c;
            }
        }
        return strongest;
    }
}