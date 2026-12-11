package models;

public class TaskNode {
    private final int taskId;
    private final String title;
    private final String requiredSkill;
    private final int prerequisiteId;
    private final int assignedEmployeeId;
    private final String assignedEmployeeName;
    private String status;

    public TaskNode(int taskId, String title, String requiredSkill, int prerequisiteId,
                    int assignedEmployeeId, String assignedEmployeeName) {
        this.taskId = taskId;
        this.title = title;
        this.requiredSkill = requiredSkill.toUpperCase();
        this.prerequisiteId = prerequisiteId;
        this.assignedEmployeeId = assignedEmployeeId;
        this.assignedEmployeeName = assignedEmployeeName;
        this.status = "IN PROGRESS";
    }

    public int getTaskId() { return taskId; }
    public String getTitle() { return title; }
    public String getRequiredSkill() { return requiredSkill; }
    public int getPrerequisiteId() { return prerequisiteId; }
    public int getAssignedEmployeeId() { return assignedEmployeeId; }
    public String getAssignedEmployeeName() { return assignedEmployeeName; }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        this.status = status;
    }
}