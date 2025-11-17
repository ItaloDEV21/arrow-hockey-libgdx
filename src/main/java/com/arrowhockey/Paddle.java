package com.arrowhockey;

import com.badlogic.gdx.math.Vector2;

public class Paddle {

    public final Vector2 position = new Vector2();
    public final Vector2 velocity = new Vector2();
    public final float radius;
    public final float speed;
    public final boolean isPlayer;

    public Paddle(float x, float y, float radius, float speed, boolean isPlayer) {
        this.position.set(x, y);
        this.radius = radius;
        this.speed = speed;
        this.isPlayer = isPlayer;
    }

    public void moveWithDirection(float dirX, float dirY, float delta) {
        if (dirX == 0 && dirY == 0) {
            velocity.set(0, 0);
            return;
        }

        float len = (float) Math.sqrt(dirX * dirX + dirY * dirY);
        dirX /= len;
        dirY /= len;

        velocity.set(dirX * speed, dirY * speed);
        position.mulAdd(velocity, delta);
    }

    public void moveTowards(float targetX, float targetY, float delta) {
        float dirX = targetX - position.x;
        float dirY = targetY - position.y;
        float dist2 = dirX * dirX + dirY * dirY;
        if (dist2 < 1f) {
            velocity.set(0, 0);
            return;
        }

        float dist = (float) Math.sqrt(dist2);
        dirX /= dist;
        dirY /= dist;

        velocity.set(dirX * speed, dirY * speed);
        position.mulAdd(velocity, delta);
    }

    public void clamp(float minX, float maxX, float minY, float maxY) {
        if (position.x < minX) position.x = minX;
        if (position.x > maxX) position.x = maxX;
        if (position.y < minY) position.y = minY;
        if (position.y > maxY) position.y = maxY;
    }
}
