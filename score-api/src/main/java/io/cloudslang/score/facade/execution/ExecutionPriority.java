/*
 * Copyright © 2014-2017 EntIT Software LLC, a Micro Focus company (L.P.)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.cloudslang.score.facade.execution;

public enum ExecutionPriority {
    HIGH(1),
    MEDIUM(2),
    LOW(3);

    public static final String SYSTEM_CONTEXT_KEY = "OO_EXECUTION_PRIORITY";
    public static final long AGING_INTERVAL_MILLIS = 5 * 60 * 1000L;

    private final int rank;

    ExecutionPriority(int rank) {
        this.rank = rank;
    }

    public int getRank() {
        return rank;
    }

    public long getAgedOrder(long enqueueTimeMillis) {
        // Adding enqueue time lets old lower-priority work outrank newly queued high-priority work.
        return (long) rank * AGING_INTERVAL_MILLIS + enqueueTimeMillis;
    }

    public static ExecutionPriority fromRank(int rank) {
        for (ExecutionPriority priority : values()) {
            if (priority.rank == rank) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unsupported execution priority rank: " + rank);
    }

    public static ExecutionPriority fromRuntimeValue(Object value) {
        if (value == null) {
            return MEDIUM;
        }
        if (value instanceof ExecutionPriority) {
            return (ExecutionPriority) value;
        }
        if (value instanceof Number) {
            return fromRank(((Number) value).intValue());
        }
        return valueOf(value.toString());
    }
}
