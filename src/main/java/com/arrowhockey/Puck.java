package com.arrowhockey;

import com.badlogic.gdx.math.Vector2;

public class Puck {

    public final Vector2 position = new Vector2();
    public final Vector2 velocity = new Vector2();

    public final float radius;

    private static final float MIN_SPEED = 200f;
    private static final float MAX_SPEED = 700f;
    private static final float HIT_SPEED_FACTOR = 1.08f;

    public Puck(float x, float y, float radius) {
        this.position.set(x, y);
        this.radius = radius;
    }

    public void update(float delta) {
        position.mulAdd(velocity, delta);
        velocity.scl(0.999f); // atrito leve
    }

    public void collideWithPaddle(Paddle paddle) {
        float dx = position.x - paddle.position.x;
        float dy = position.y - paddle.position.y;
        float dist2 = dx * dx + dy * dy;

        float minDist = radius + paddle.radius;
        if (dist2 >= minDist * minDist) return;

        float dist = (float) Math.sqrt(dist2);
        if (dist == 0) {
            dx = 1;
            dy = 0;
            dist = 1;
        }

        float nx = dx / dist;
        float ny = dy / dist;

        float overlap = minDist - dist;
        position.x += nx * overlap;
        position.y += ny * overlap;

        Vector2 relativeVel = new Vector2(velocity).sub(paddle.velocity);
        float velAlongNormal = relativeVel.x * nx + relativeVel.y * ny;

        if (velAlongNormal > 0) return;

        float restitution = 1.2f;
        float impulse = -(1 + restitution) * velAlongNormal;

        velocity.x += impulse * nx;
        velocity.y += impulse * ny;

        float dot = velocity.x * nx + velocity.y * ny;
        if (dot < 0) {
            velocity.x -= 2 * dot * nx;
            velocity.y -= 2 * dot * ny;
        }

        float speed = velocity.len();
        if (speed < MIN_SPEED) speed = MIN_SPEED;
        speed *= HIT_SPEED_FACTOR;
        if (speed > MAX_SPEED) speed = MAX_SPEED;
        velocity.setLength(speed);
    }
}
