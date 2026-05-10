package com.mycompany.memoryallocationjava;

public class Hole {
    int start;
    int size;

    public Hole(int start, int size) {
        this.start = start;
        this.size = size;
    }

    public int getEnd() {
        return start + size;
    }
}
