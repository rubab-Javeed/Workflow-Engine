package ui;

import java.util.List;
import models.*;

public class MainAppBridge {
    public static Employee authenticate(String id, String token) {
        return getMain().authenticate(id, token);
    }

    public static List<TaskNode> getTasksForEmployee(String name) {
        return getMain().getTasksForEmployee(name);
    }

    public static boolean completeTask(int taskId) {
        return getMain().completeTask(taskId);
    }

    public static boolean registerEmployee(int id, String name, String cipher, List<String> skills) {
        return getMain().registerEmployee(id, name, cipher, skills);
    }

    public static boolean terminateEmployee(int id) {
        return getMain().terminateEmployee(id);
    }

    public static String compileTeamCluster(String key, String skill) {
        return getMain().compileTeamCluster(key, skill);
    }

    public static String autoRouteTask(String title, String skill, int prereqId) {
        return getMain().autoRouteTask(title, skill, prereqId);
    }

    public static List<Employee> getAllEmployees() {
        return getMain().getAllEmployees();
    }

    public static List<ProjectCluster> getProjectClusters() {
        return getMain().getProjectClusters();
    }

    public static List<TaskNode> getTopologicalRoadmap() {
        return getMain().getTopologicalRoadmap();
    }

    public static void recordMessage(String sender, String receiver, String msg) {
        getMain().recordMessage(sender, receiver, msg);
    }

    public static List<String> getMessagesFrom(String sender, String receiver) {
        return getMain().getMessagesFrom(sender, receiver);
    }

    private static dynamicMainWrapper getMain() {
        return new dynamicMainWrapper();
    }

    private static class dynamicMainWrapper {
        Employee authenticate(String id, String token) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (Employee) c.getMethod("authenticate", String.class, String.class).invoke(null, id, token);
            } catch (Exception e) { return null; }
        }

        @SuppressWarnings("unchecked")
        List<TaskNode> getTasksForEmployee(String name) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (List<TaskNode>) c.getMethod("getTasksForEmployee", String.class).invoke(null, name);
            } catch (Exception e) { return List.of(); }
        }

        boolean completeTask(int taskId) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (Boolean) c.getMethod("completeTask", int.class).invoke(null, taskId);
            } catch (Exception e) { return false; }
        }

        boolean registerEmployee(int id, String name, String cipher, List<String> skills) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (Boolean) c.getMethod("registerEmployee", int.class, String.class, String.class, List.class)
                        .invoke(null, id, name, cipher, skills);
            } catch (Exception e) { return false; }
        }

        boolean terminateEmployee(int id) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (Boolean) c.getMethod("terminateEmployee", int.class).invoke(null, id);
            } catch (Exception e) { return false; }
        }

        String compileTeamCluster(String key, String skill) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (String) c.getMethod("compileTeamCluster", String.class, String.class).invoke(null, key, skill);
            } catch (Exception e) { return ""; }
        }

        String autoRouteTask(String title, String skill, int prereqId) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (String) c.getMethod("autoRouteTask", String.class, String.class, int.class)
                        .invoke(null, title, skill, prereqId);
            } catch (Exception e) { return ""; }
        }

        @SuppressWarnings("unchecked")
        List<Employee> getAllEmployees() {
            try {
                Class<?> c = Class.forName("MainApp");
                return (List<Employee>) c.getMethod("getAllEmployees").invoke(null);
            } catch (Exception e) { return List.of(); }
        }

        @SuppressWarnings("unchecked")
        List<ProjectCluster> getProjectClusters() {
            try {
                Class<?> c = Class.forName("MainApp");
                return (List<ProjectCluster>) c.getMethod("getProjectClusters").invoke(null);
            } catch (Exception e) { return List.of(); }
        }

        @SuppressWarnings("unchecked")
        List<TaskNode> getTopologicalRoadmap() {
            try {
                Class<?> c = Class.forName("MainApp");
                return (List<TaskNode>) c.getMethod("getTopologicalRoadmap").invoke(null);
            } catch (Exception e) { return List.of(); }
        }

        void recordMessage(String sender, String receiver, String msg) {
            try {
                Class<?> c = Class.forName("MainApp");
                c.getMethod("recordMessage", String.class, String.class, String.class).invoke(null, sender, receiver, msg);
            } catch (Exception ignored) {}
        }

        @SuppressWarnings("unchecked")
        List<String> getMessagesFrom(String sender, String receiver) {
            try {
                Class<?> c = Class.forName("MainApp");
                return (List<String>) c.getMethod("getMessagesFrom", String.class, String.class).invoke(null, sender, receiver);
            } catch (Exception e) { return List.of(); }
        }
    }
}