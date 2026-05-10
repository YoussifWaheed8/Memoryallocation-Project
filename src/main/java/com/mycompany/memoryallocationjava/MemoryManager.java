package com.mycompany.memoryallocationjava;

import java.util.ArrayList;

public class MemoryManager {

    int totalMemorySize;
    ArrayList<Hole> holes;
    ArrayList<Process> processes;

    public MemoryManager(int totalMemorySize) {
        this.totalMemorySize = totalMemorySize;
        holes = new ArrayList<>();
        processes = new ArrayList<>();
    }
    // ADD HOLE
    public void addHole(int start, int size) {

        holes.add(new Hole(start, size));
    }
    // FIRST FIT
    public boolean allocateFirstFit(Process process) {
        ArrayList<Hole> originalHoles =
                copyHoles();

        for (Segment segment : process.segments) {
            boolean allocated = false;
            for (int i = 0; i < holes.size(); i++) {
                Hole hole = holes.get(i);
                if (hole.size >= segment.size) {
                    segment.baseAddress = hole.start;
                    hole.start += segment.size;
                    hole.size -= segment.size;
                    if (hole.size == 0) {
                        holes.remove(i);
                    }
                    allocated = true;
                    break;
                }
            }
            // IF ONE SEGMENT FAILS
            if (!allocated) {
                holes = originalHoles;
                resetProcess(process);
                return false;
            }
        }
        processes.add(process);
        return true;
    }
    // BEST FIT
    public boolean allocateBestFit(Process process) {
        ArrayList<Hole> originalHoles =
                copyHoles();
        for (Segment segment : process.segments) {
            int bestIndex = -1;
            for (int i = 0; i < holes.size(); i++) {
                Hole hole = holes.get(i);
                if (hole.size >= segment.size) {
                    if (bestIndex == -1 ||
                            hole.size <
                                    holes.get(bestIndex).size) {
                        bestIndex = i;
                    }
                }
            }
            // NO HOLE FOUND
            if (bestIndex == -1) {
                holes = originalHoles;
                resetProcess(process);
                return false;
            }
            Hole bestHole = holes.get(bestIndex);
            segment.baseAddress = bestHole.start;
            bestHole.start += segment.size;
            bestHole.size -= segment.size;
            if (bestHole.size == 0) {
                holes.remove(bestIndex);
            }
        }
        processes.add(process);
        return true;
    }
    // DEALLOCATE
    public void deallocateProcess(String processName) {
        Process target = null;
        for (Process p : processes) {
            if (p.processName.equalsIgnoreCase(processName)) {
                target = p;
                break;
            }
        }
        if (target == null) {
            return;
        }
        for (Segment s : target.segments) {
            holes.add(
                    new Hole(
                            s.baseAddress,
                            s.size
                    )
            );
        }
        processes.remove(target);
        mergeHoles();
    }
    // MERGE HOLES
    public void mergeHoles() {
        holes.sort(
                (h1, h2)
                        -> h1.start - h2.start
        );
        for (int i = 0;
             i < holes.size() - 1;
             i++) {
            Hole current = holes.get(i);
            Hole next = holes.get(i + 1);
            if (current.start + current.size
                    == next.start) {
                current.size += next.size;
                holes.remove(i + 1);
                i--;
            }
        }
    }
    // COPY HOLES
    public ArrayList<Hole> copyHoles() {
        ArrayList<Hole> copy =
                new ArrayList<>();
        for (Hole h : holes) {
            copy.add(
                    new Hole(h.start, h.size)
            );
        }
        return copy;
    }
    // RESET PROCESS
    public void resetProcess(Process process) {
        for (Segment s : process.segments) {
            s.baseAddress = -1;
        }
    }
    // GETTERS
    public ArrayList<Hole> getHoles() {
        return holes;
    }
    public ArrayList<Process> getProcesses() {
        return processes;
    }
}