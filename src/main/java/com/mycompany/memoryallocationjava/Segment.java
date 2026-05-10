package com.mycompany.memoryallocationjava;

public class Segment {
    String name;
    int size;
    int baseAddress;

    public Segment(String name, int size) {
        this.name = name;
        this.size = size;
        this.baseAddress = -1;
    }
}