package studyhub.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Builder — constructs an immutable booking request step by step.
 */
public final class BookingRequest {

    private final String userId;
    private final String roomId;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final UserRole role;

    private BookingRequest(Builder builder) {
        this.userId = builder.userId;
        this.roomId = builder.roomId;
        this.start = builder.start;
        this.end = builder.end;
        this.role = builder.role;
    }

    public String getUserId() {
        return userId;
    }

    public String getRoomId() {
        return roomId;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public UserRole getRole() {
        return role;
    }

    public long durationHours() {
        long hours = java.time.Duration.between(start, end).toHours();
        return Math.max(hours, 1);
    }

    @Override
    public String toString() {
        return "BookingRequest{user=" + userId + ", room=" + roomId
                + ", " + start + " -> " + end + ", role=" + role + "}";
    }

    public static class Builder {
        private String userId;
        private String roomId;
        private LocalDateTime start;
        private LocalDateTime end;
        private UserRole role = UserRole.STUDENT;

        public Builder userId(String userId) {
            this.userId = userId;
            return this;
        }

        public Builder roomId(String roomId) {
            this.roomId = roomId;
            return this;
        }

        public Builder start(LocalDateTime start) {
            this.start = start;
            return this;
        }

        public Builder end(LocalDateTime end) {
            this.end = end;
            return this;
        }

        public Builder role(UserRole role) {
            this.role = role;
            return this;
        }

        public BookingRequest build() {
            Objects.requireNonNull(userId, "userId required");
            Objects.requireNonNull(roomId, "roomId required");
            Objects.requireNonNull(start, "start required");
            Objects.requireNonNull(end, "end required");
            Objects.requireNonNull(role, "role required");
            if (!end.isAfter(start)) {
                throw new IllegalArgumentException("end must be after start");
            }
            return new BookingRequest(this);
        }
    }
}
