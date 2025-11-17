package com.arrowhockey;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class Goal {

    private final float centerX;
    private final float width;
    private final boolean topGoal;
    private final float worldHeight;

    public Goal(float centerX, float width, boolean topGoal, float worldHeight) {
        this.centerX = centerX;
        this.width = width;
        this.topGoal = topGoal;
        this.worldHeight = worldHeight;
    }

    public boolean isWithinHorizontalRange(float x) {
        float halfWidth = width / 2f;
        return x >= centerX - halfWidth && x <= centerX + halfWidth;
    }

    public boolean isGoal(Puck puck) {
        float halfWidth = width / 2f;
        boolean inX = puck.position.x >= centerX - halfWidth &&
                puck.position.x <= centerX + halfWidth;

        if (!inX) return false;

        if (topGoal) {
            // Gol da CPU (em cima)
            return puck.position.y + puck.radius >= worldHeight;
        } else {
            // Gol do Player (em baixo)
            return puck.position.y - puck.radius <= 0;
        }
    }

    public void render(ShapeRenderer renderer, float r, float g, float b) {
        float halfWidth = width / 2f;

        float mouthHeight = 10f;    // "boca" do gol na borda
        float depth = 40f;          // profundidade das traves para dentro do campo
        float postWidth = 10f;      // largura das traves
        float barHeight = 8f;       // espessura da trave superior

        if (topGoal) {
            // ----------------- GOL DA CPU (EM CIMA) -----------------
            float mouthY = worldHeight - mouthHeight;

            // Faixa colorida na entrada do gol
            renderer.setColor(r, g, b, 0.8f);
            renderer.rect(centerX - halfWidth, mouthY, width, mouthHeight);

            // Traves e travessão brancos
            renderer.setColor(1f, 1f, 1f, 1f);

            float leftX = centerX - halfWidth;
            float rightX = centerX + halfWidth - postWidth;
            float innerY = worldHeight - depth;

            // Trave esquerda
            renderer.rect(leftX, innerY, postWidth, depth);

            // Trave direita
            renderer.rect(rightX, innerY, postWidth, depth);

            // Travessão
            renderer.rect(leftX, innerY + depth - barHeight, width, barHeight);

        } else {
            // ----------------- GOL DO PLAYER (EM BAIXO) -----------------
            float mouthY = 0f;

            // Faixa colorida na entrada do gol
            renderer.setColor(r, g, b, 0.8f);
            renderer.rect(centerX - halfWidth, mouthY, width, mouthHeight);

            // Traves e travessão brancos
            renderer.setColor(1f, 1f, 1f, 1f);

            float leftX = centerX - halfWidth;
            float rightX = centerX + halfWidth - postWidth;
            float innerY = 0f;

            // Trave esquerda
            renderer.rect(leftX, innerY, postWidth, depth);

            // Trave direita
            renderer.rect(rightX, innerY, postWidth, depth);

            // Travessão
            renderer.rect(leftX, innerY, width, barHeight);
        }
    }
}
