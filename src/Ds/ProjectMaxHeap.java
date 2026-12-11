package ds;

import java.util.*;
import models.ProjectCluster;

/**
 * Max-Heap (PriorityQueue with reverse order) ranking project clusters by priority score.
 */
public class ProjectMaxHeap {
    private final PriorityQueue<ProjectCluster> heap = new PriorityQueue<>(Comparator.reverseOrder());

    public void insert(ProjectCluster cluster) {
        heap.offer(cluster);
    }

    public ProjectCluster peekMax() {
        return heap.peek();
    }

    public ProjectCluster extractMax() {
        return heap.poll();
    }

    public List<ProjectCluster> getSortedSnapshot() {
        List<ProjectCluster> list = new ArrayList<>(heap);
        list.sort(Comparator.reverseOrder());
        return list;
    }
}