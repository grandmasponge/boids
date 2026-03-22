package com.boids;

import static com.raylib.Colors.BLUE;
import static com.raylib.Raylib.*;

import java.util.ArrayList;

import javax.swing.text.Position;

import com.raylib.Raylib.*;

public class Bird {
    private Vector2 Position;
    private Vector2 Velocity;
    private float orientation;

    private final float width = 20;
    private final float height = 20;
    private float maxSpeed = 6f;
    private float minSpeed = 3f;
    private float turnFactor = 0.2f;

    private float maxDistance = 8.f;
    public static int WIDTH = 2560;
    public static int HEIGHT = 1600;

    public Bird(float x_pos, float y_pos, float x_vel, float y_vel) {
        this.Position = new Vector2().x(x_pos).y(y_pos);
        this.Velocity = new Vector2().x(x_vel).y(y_vel);

        this.orientation = (float) Math.atan2(y_vel, x_vel) + (float) (Math.PI / 2);
    }

    public void drawBird() {
        float x = Position.x();
        float y = Position.y();

        Vector2 bl = new Vector2().x(x - (width / 2)).y(y + (height / 2));
        Vector2 top = new Vector2().x(x).y(y - (height / 2));
        Vector2 br = new Vector2().x(x + (width / 2)).y(y + (height / 2));

        Vector2 bl_sub = Vector2Subtract(bl, this.Position);
        Vector2 top_sub = Vector2Subtract(top, this.Position);
        Vector2 br_sub = Vector2Subtract(br, this.Position);

        bl_sub = Vector2Rotate(bl_sub, this.orientation);
        top_sub = Vector2Rotate(top_sub, this.orientation);
        br_sub = Vector2Rotate(br_sub, this.orientation);

        bl = Vector2Add(bl_sub, this.Position);
        top = Vector2Add(top_sub, this.Position);
        br = Vector2Add(br_sub, this.Position);

        DrawTriangle(top, bl, br, BLUE);
    }

    public void update(ArrayList<Bird> boids) {
        this.Position = Vector2Add(this.Position, this.Velocity);

        Vector2 cohesion = limit(Vector2Scale(this.Cohesion(boids), 0.0005f), 100f);
        Vector2 separation = limit(Vector2Scale(this.Separation(boids), 0.5f), 100f);
        Vector2 alignment = limit(Vector2Scale(this.Alignment(boids), 0.05f), 50f);

        Vector2 acceleration = new Vector2();
        acceleration = Vector2Add(acceleration, cohesion);
        acceleration = Vector2Add(acceleration, separation);
        acceleration = Vector2Add(acceleration, alignment);

        this.Velocity = Vector2Add(this.Velocity, acceleration);

        float x = this.Position.x();
        float y = this.Position.y();
        float vx = this.Velocity.x();
        float vy = this.Velocity.y();

        if (x < 200) {
            vx += this.turnFactor;
        } else if (x > WIDTH - 200) {
            vx -= this.turnFactor;
        }

        if (y < 200) {
            vy += this.turnFactor;
        } else if (y > HEIGHT - 200) {
            vy -= this.turnFactor;
        }

    

        this.Position = new Vector2().x(x).y(y);
        this.Velocity = new Vector2().x(vx).y(vy);

        this.orientation = (float) Math.atan2(vy, vx) + (float) (Math.PI / 2);

        float speed = Vector2Length(this.Velocity);
        if (speed > this.maxSpeed) {
            this.Velocity = Vector2Scale(Vector2Normalize(this.Velocity), this.maxSpeed);
        }
        else if (speed < this.minSpeed) {
            this.Velocity = Vector2Scale(Vector2Normalize(this.Velocity), this.minSpeed);
        }

    }

    private Vector2 limit(Vector2 v, float max) {
        float len = Vector2Length(v);
        if (len > max) {
            return Vector2Scale(Vector2Normalize(v), max);
        }
        return v;
    }

    public Vector2 Cohesion(ArrayList<Bird> boids) {
        Vector2 avg = new Vector2();
        int count = 0;
        for (Bird boid : boids) {
            float dist = Vector2Distance(this.getPosition(), boid.getPosition());

            if (boid != this && dist < this.maxDistance) {
                avg = Vector2Add(avg, boid.getPosition());
                count++;
            }
        }

        if (count == 0) {
            return avg;
        }

        float invCount = 1.0f / count;
        avg = Vector2Scale(avg, invCount);
        Vector2 desired = Vector2Subtract(avg, this.Position);

        return desired;

    }

    public Vector2 Alignment(ArrayList<Bird> boids) {
        Vector2 avg = new Vector2();
        int count = 0;
        for (Bird boid : boids) {
            if (boid != this) {
                avg = Vector2Add(avg, boid.getVelocity());
                count++;
            }
        }

        if (count == 0) {
            return avg;
        }

        float invCount = 1.0f / count;
        avg = Vector2Scale(avg, invCount);

        Vector2 desired = Vector2Subtract(avg, this.Velocity);
        return desired;

    }

    public Vector2 Separation(ArrayList<Bird> nearbyBoids) {
        Vector2 steer = new Vector2().x(0).y(0);

        if (nearbyBoids.isEmpty()) {
            return steer;
        }

        for (Bird other : nearbyBoids) {
            float dist = Vector2Distance(this.Position, other.getPosition());

            if (dist < this.maxDistance) {
                Vector2 diff = Vector2Subtract(other.getPosition(), this.getPosition());
                steer = Vector2Subtract(steer, diff);
            }
        }

       
        return steer;
    }

    public Vector2 getPosition() {
        return this.Position;
    }

    public Vector2 getVelocity() {
        return this.Velocity;
    }
}