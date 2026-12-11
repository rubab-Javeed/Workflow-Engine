package ds;

import java.util.*;
import models.Employee;

/**
 * O(1) average lookup indexing employees by normalized skill tags.
 */
public class SkillHashMap {
    private final Map<String, List<Employee>> skillIndex = new HashMap<>();

    public void indexEmployee(Employee emp) {
        for (String skill : emp.getSkills()) {
            String key = skill.trim().toUpperCase();
            skillIndex.computeIfAbsent(key, k -> new ArrayList<>());
            if (!skillIndex.get(key).contains(emp)) {
                skillIndex.get(key).add(emp);
            }
        }
    }

    public void removeEmployee(Employee emp) {
        for (List<Employee> list : skillIndex.values()) {
            list.removeIf(e -> e.getId() == emp.getId());
        }
    }

    public List<Employee> getEmployeesBySkill(String skill) {
        if (skill == null) return Collections.emptyList();
        String key = skill.trim().toUpperCase();
        if (skillIndex.containsKey(key) && !skillIndex.get(key).isEmpty()) {
            return new ArrayList<>(skillIndex.get(key));
        }
        // Fallback match for slash/alias skills like UI/UX or BACKEND
        List<Employee> matches = new ArrayList<>();
        for (Map.Entry<String, List<Employee>> entry : skillIndex.entrySet()) {
            if (entry.getKey().contains(key) || key.contains(entry.getKey())) {
                for (Employee e : entry.getValue()) {
                    if (!matches.contains(e)) matches.add(e);
                }
            }
        }
        return matches;
    }

    public Set<String> getAllSkills() {
        return new TreeSet<>(skillIndex.keySet());
    }
}