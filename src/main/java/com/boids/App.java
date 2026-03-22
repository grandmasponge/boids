package com.boids;

import static com.raylib.Colors.*;
import static com.raylib.Raylib.*;

import java.util.ArrayList;

import com.raylib.Raylib.Camera2D;
import com.raylib.Raylib.Vector2;

public class App 
{
    public static int WIDTH = 2560;
    public static int HEIGHT = 1600;

    public static int BOID_POPULATION = 50;
    public static float BIRD_VIEW_DIFFRENCE = 200.0f;


    public static Boolean IsNegative() {
        return Math.random() < 0.5;
    } 

    public static ArrayList<Bird> getSurroundingBirds(Bird boid, ArrayList<Bird> birds) {
        ArrayList<Bird> viewable = new ArrayList<Bird>();
        Vector2 current_bird_pos = boid.getPosition();
        float current_x = current_bird_pos.x();
        float current_y = current_bird_pos.y();

        for (Bird b: birds) {
            float distance = Math.abs(Vector2Distance(current_bird_pos, b.getPosition()));

            if (distance <= BIRD_VIEW_DIFFRENCE && b != boid) {
                viewable.add(b);
            }
        }
 
        return viewable;
    }
    

    public static void main( String[] args )
    {
        InitWindow(WIDTH, HEIGHT, "BOIDS");
        SetTargetFPS(120);
        Camera2D camera2d = new Camera2D()
        .target(new Vector2().x(WIDTH / 2).y(HEIGHT / 2)) 
        .offset(new Vector2().x(WIDTH / 2).y(HEIGHT / 2)) 
        .rotation(0.0f)
        .zoom(1.0f);

     
        ArrayList<Bird> birds = new ArrayList<Bird>();
        for (int i = 0; i < BOID_POPULATION; i++) {
            float x_pos = (float) (Math.random() * WIDTH);
            float y_pos = (float) (Math.random() * HEIGHT);
            float x_vel = (float) Math.floor(Math.random() * (100 - 10 + 1) + 10);
            float y_vel = (float) Math.floor(Math.random() * (100 - 10 + 1) + 10);

            
            if (IsNegative()) {
                x_vel = x_vel * -1;
            }
            if (IsNegative()) {
                y_vel = y_vel * -1;
            }

            Bird boid = new Bird(x_pos, y_pos, x_vel, y_vel);
            birds.add(boid);
        }   
        
        while (!WindowShouldClose()) {
            //Clear Screen
            BeginDrawing();
            BeginMode2D(camera2d);

            ClearBackground(BLACK);
            for (Bird boid : birds) {
                ArrayList<Bird> viewable = getSurroundingBirds(boid, birds);

                boid.update(viewable);
                boid.drawBird();
            }

            EndMode2D();
            EndDrawing();
        }
        CloseWindow();
    }
}
