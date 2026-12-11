package models;

public class ProjectCluster implements Comparable<ProjectCluster> {
    private final int projectId;
    private final String clusterKey;
    private final String primarySkill;
    private final int boundEmployeeId;
    private final String boundEmployeeName;
    private final double budgetScore;
    private final int urgencyScore;
    private String executionState;

    public ProjectCluster(int projectId, String clusterKey, String primarySkill,
                          int boundEmployeeId, String boundEmployeeName,
                          double budgetScore, int urgencyScore) {
        this.projectId = projectId;
        this.clusterKey = clusterKey;
        this.primarySkill = primarySkill.toUpperCase();
        this.boundEmployeeId = boundEmployeeId;
        this.boundEmployeeName = boundEmployeeName;
        this.budgetScore = budgetScore;
        this.urgencyScore = urgencyScore;
        this.executionState = "IN PROGRESS";
    }

    public int getProjectId() { return projectId; }
    public String getClusterKey() { return clusterKey; }
    public String getPrimarySkill() { return primarySkill; }
    public int getBoundEmployeeId() { return boundEmployeeId; }
    public String getBoundEmployeeName() { return boundEmployeeName; }
    public double getBudgetScore() { return budgetScore; }
    public int getUrgencyScore() { return urgencyScore; }
    public String getExecutionState() { return executionState; }
    public void setExecutionState(String executionState) { this.executionState = executionState; }

    public double getPriorityScore() {
        return (urgencyScore * 100.0) + budgetScore;
    }

    @Override
    public int compareTo(ProjectCluster other) {
        return Double.compare(this.getPriorityScore(), other.getPriorityScore());
    }
}