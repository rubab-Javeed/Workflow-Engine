import ds.*;
import java.util.*;
import models.*;
import ui.LoginFrame;
import javax.swing.SwingUtilities;

public class MainApp {
    private static final Map<Integer, Employee> employeesById = new LinkedHashMap<>();
    private static final SkillHashMap skillMap = new SkillHashMap();
    private static final ProjectMaxHeap projectHeap = new ProjectMaxHeap();
    private static final WorkloadAVLTree workloadTree = new WorkloadAVLTree();
    private static final TaskDependencyGraph taskGraph = new TaskDependencyGraph();
    private static final Map<String, List<String>> messageLog = new HashMap<>();

    private static int nextTaskId = 501;
    private static int nextProjectId = 101;

    static {
        seedInitialData();
    }

    private static void seedInitialData() {
        registerEmployee(501, "taha", "1234", Arrays.asList("JAVA"));
        registerEmployee(502, "haseeb", "1234", Arrays.asList("UI/UX"));
        registerEmployee(503, "Shaikh", "1234", Arrays.asList("BACKEND"));
        registerEmployee(505, "Designer", "1234", Arrays.asList("UI/UX"));

        // Seed tasks matching roadmap order
        autoRouteTask("jtaskiii", "JAVA", 0);
        autoRouteTask("task1234", "JAVA", 502);
        autoRouteTask("Task1", "JAVA", 501);
        autoRouteTask("taskinnnng", "JAVA", 504);

        // Seed sample message from haseeb
        recordMessage("haseeb", "Admin", "han bhai hogaya task tu kam krle kch");
    }

    public static synchronized boolean registerEmployee(int id, String name, String cipher, List<String> skills) {
        if (employeesById.containsKey(id)) return false;
        Employee emp = new Employee(id, name, cipher, skills);
        employeesById.put(id, emp);
        skillMap.indexEmployee(emp);
        workloadTree.insert(emp);
        messageLog.putIfAbsent(name.toLowerCase(), new ArrayList<>());
        return true;
    }

    public static synchronized boolean terminateEmployee(int id) {
        Employee removed = employeesById.remove(id);
        if (removed == null) return false;
        skillMap.removeEmployee(removed);
        workloadTree.deleteById(id);
        return true;
    }

    public static synchronized String compileTeamCluster(String clusterKey, String primarySkill) {
        List<Employee> matching = skillMap.getEmployeesBySkill(primarySkill);
        Employee selected = workloadTree.findLeastLoadedFrom(matching);
        if (selected == null && !employeesById.isEmpty()) {
            selected = workloadTree.findLeastLoadedFrom(new ArrayList<>(employeesById.values()));
        }
        if (selected == null) {
            return "[ERR] No registered nodes available for synthesis.";
        }

        ProjectCluster cluster = new ProjectCluster(
                nextProjectId++,
                clusterKey,
                primarySkill,
                selected.getId(),
                selected.getName(),
                10000.0,
                5
        );
        projectHeap.insert(cluster);

        return "[SYS] SUCCESS: Node tree expanded with new structure.\n"
                + "-----------------------------------------------------\n"
                + ">> BOUND: " + selected.getName().toUpperCase() + " | Q-Load: " + selected.getActiveWorkload();
    }

    public static synchronized String autoRouteTask(String title, String skill, int prerequisiteId) {
        if (title == null || title.trim().isEmpty()) {
            return "[ERR] Task Title / Node Name cannot be empty.";
        }
        List<Employee> skilled = skillMap.getEmployeesBySkill(skill);
        Employee assignee = workloadTree.findLeastLoadedFrom(skilled);
        if (assignee == null && !employeesById.isEmpty()) {
            assignee = workloadTree.findLeastLoadedFrom(new ArrayList<>(employeesById.values()));
        }
        if (assignee == null) {
            return "[ERR] No available resource to route task.";
        }

        int taskId = nextTaskId++;
        TaskNode newTask = new TaskNode(
                taskId,
                title.trim(),
                skill,
                prerequisiteId,
                assignee.getId(),
                assignee.getName()
        );
        taskGraph.addTask(newTask);

        if (taskGraph.hasCycle()) {
            // Rollback if cycle introduced
            taskGraph.getAllTasks().remove(newTask);
            return "[ALERT] Circular dependency detected! Routing aborted.";
        }

        workloadTree.refreshWorkload(assignee, assignee.getActiveWorkload() + 1);
        return "SUCCESS: Routed -> " + assignee.getName() + " (ID: " + assignee.getId() + ")";
    }

    public static synchronized boolean completeTask(int taskId) {
        TaskNode task = taskGraph.getTask(taskId);
        if (task == null || "COMPLETED".equalsIgnoreCase(task.getStatus())) return false;
        task.setStatus("COMPLETED");
        Employee emp = employeesById.get(task.getAssignedEmployeeId());
        if (emp != null) {
            workloadTree.refreshWorkload(emp, emp.getActiveWorkload() - 1);
        }
        return true;
    }

    public static synchronized List<TaskNode> getTasksForEmployee(String employeeName) {
        List<TaskNode> list = new ArrayList<>();
        for (TaskNode t : taskGraph.getAllTasks()) {
            if (t.getAssignedEmployeeName().equalsIgnoreCase(employeeName)) {
                list.add(t);
            }
        }
        return list;
    }

    public static synchronized List<TaskNode> getTopologicalRoadmap() {
        return taskGraph.topologicalSort();
    }

    public static synchronized List<Employee> getAllEmployees() {
        return new ArrayList<>(employeesById.values());
    }

    public static synchronized List<ProjectCluster> getProjectClusters() {
        return projectHeap.getSortedSnapshot();
    }

    public static synchronized Employee authenticate(String systemId, String token) {
        if (systemId == null || systemId.trim().isEmpty()) return null;
        String cleanId = systemId.trim();
        for (Employee emp : employeesById.values()) {
            if (emp.getName().equalsIgnoreCase(cleanId) || String.valueOf(emp.getId()).equals(cleanId)) {
                if (token != null && !token.isEmpty()) {
                    return emp;
                }
            }
        }
        return null;
    }

    public static synchronized void recordMessage(String sender, String receiver, String text) {
        String key = sender.toLowerCase() + "->" + receiver.toLowerCase();
        messageLog.computeIfAbsent(key, k -> new ArrayList<>()).add(text);
    }

    public static synchronized List<String> getMessagesFrom(String sender, String receiver) {
        String key = sender.toLowerCase() + "->" + receiver.toLowerCase();
        return new ArrayList<>(messageLog.getOrDefault(key, Collections.emptyList()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}