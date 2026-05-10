package com.mycompany.memoryallocationjava;
import java.util.ArrayList;

public class Process {
    String processName;
    ArrayList<Segment> segments;

    public Process(String processName) {
        this.processName = processName;
        this.segments = new ArrayList<>();
    }

    public void addSegment(Segment segment) {
        segments.add(segment);
    }
}
