package ds;

import java.util.*;
import models.TaskNode;

/**
 * Adjacency-list directed task graph with DFS cycle detection
 * and topological ordering for execution roadmaps.
 */
public class TaskDependencyGraph {
    private final Map<Integer, TaskNode> tasks = new LinkedHashMap<>();
    private final Map<Integer, List<Integer>> adjList = new HashMap<>();

    public void addTask(TaskNode task) {
        tasks.put(task.getTaskId(), task);
        adjList.putIfAbsent(task.getTaskId(), new ArrayList<>());
        if (task.getPrerequisiteId() > 0 && tasks.containsKey(task.getPrerequisiteId())) {
            adjList.putIfAbsent(task.getPrerequisiteId(), new ArrayList<>());
            adjList.get(task.getPrerequisiteId()).add(task.getTaskId());
        }
    }

    public TaskNode getTask(int taskId) {
        return tasks.get(taskId);
    }

    public Collection<TaskNode> getAllTasks() {
        return tasks.values();
    }

    public boolean hasCycle() {
        Set<Integer> visiting = new HashSet<>();
        Set<Integer> visited = new HashSet<>();
        for (Integer id : tasks.keySet()) {
            if (!visited.contains(id) && dfsCycle(id, visiting, visited)) {
                return true;
            }
        }
        return false;
    }

    private boolean dfsCycle(int nodeId, Set<Integer> visiting, Set<Integer> visited) {
        visiting.add(nodeId);
        for (int nextId : adjList.getOrDefault(nodeId, Collections.emptyList())) {
            if (visiting.contains(nextId)) return true;
            if (!visited.contains(nextId) && dfsCycle(nextId, visiting, visited)) return true;
        }
        visiting.remove(nodeId);
        visited.add(nodeId);
        return false;
    }

    public List<TaskNode> topologicalSort() {
        Map<Integer, Integer> inDegree = new HashMap<>();
        for (Integer id : tasks.keySet()) {
            inDegree.put(id, 0);
        }
        for (Map.Entry<Integer, List<Integer>> entry : adjList.entrySet()) {
            for (int dest : entry.getValue()) {
                inDegree.put(dest, inDegree.getOrDefault(dest, 0) + 1);
            }
        }

        Queue<Integer> queue = new LinkedList<>();
        for (Map.Entry<Integer, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) queue.offer(entry.getKey());
        }

        List<TaskNode> ordered = new ArrayList<>();
        while (!queue.isEmpty()) {
            int currId = queue.poll();
            TaskNode node = tasks.get(currId);
            if (node != null) ordered.add(node);

            for (int nextId : adjList.getOrDefault(currId, Collections.emptyList())) {
                inDegree.put(nextId, inDegree.get(nextId) - 1);
                if (inDegree.get(nextId) == 0) {
                    queue.offer(nextId);
                }
            }
        }

        if (ordered.size() < tasks.size()) {
            for (TaskNode node : tasks.values()) {
                if (!ordered.contains(node)) ordered.add(node);
            }
        }
        return ordered;
    }
}