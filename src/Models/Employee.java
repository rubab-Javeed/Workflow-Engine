package models;

import java.util.ArrayList;
import java.util.List;

public class Employee {
    private final int id;
    private final String name;
    private final String cipher;
    private final List<String> skills;
    private int activeWorkload;

    public Employee(int id, String name, String cipher, List<String> skills) {
        this.id = id;
        this.name = name;
        this.cipher = cipher;
        this.skills = new ArrayList<>();
        for (String s : skills) {
            String trimmed = s.trim();
            if (!trimmed.isEmpty()) {
                this.skills.add(trimmed.toUpperCase());
            }
        }
        this.activeWorkload = 0;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCipher() { return cipher; }
    public List<String> getSkills() { return skills; }
    public int getActiveWorkload() { return activeWorkload; }

    public void setActiveWorkload(int activeWorkload) {
        this.activeWorkload = Math.max(0, activeWorkload);
    }

    public void incrementWorkload() {
        this.activeWorkload++;
    }

    public void decrementWorkload() {
        this.activeWorkload = Math.max(0, this.activeWorkload - 1);
    }

    public boolean hasSkill(String skill) {
        if (skill == null) return false;
        String target = skill.trim().toUpperCase();
        for (String s : skills) {
            if (s.equalsIgnoreCase(target) || s.contains(target) || target.contains(s)) {
                return true;
            }
        }
        return false;
    }

    public String getSkillsFormatted() {
        return String.join(", ", skills);
    }
}