package com.opd.tokenengine.model;

import lombok.Getter;

@Getter
public enum Priority {
    EMERGENCY(5),
    PAID_PRIORITY(4),
    FOLLOW_UP(3),
    WALK_IN(2),
    ONLINE(1);

    private final int level;

    Priority(int level) {
        this.level = level;
    }
}
