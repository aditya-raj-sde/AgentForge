package com.adityaraj.distributed_lovable.common_lib.dto;

public record ProjectFileNode(
        String path
) {
    @Override
    public String toString() {
        return path;
    }
}
