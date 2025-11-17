package com.arrowhockey;

public class CpuController {

    // Valores menores => CPU prevê menos bem o movimento da bola
    private static final float ATTACK_PREDICTION = 0.35f;
    private static final float DEFENSE_PREDICTION = 0.2f;

    // Região de perigo perto do gol da CPU
    private static final float DANGER_DISTANCE_Y = 140f;

    public void update(Paddle cpu, Puck puck, float delta,
                       float worldWidth, float worldHeight) {

        float halfY = worldHeight / 2f;
        float puckY = puck.position.y;

        float minCpuY = halfY + cpu.radius;
        float maxCpuY = worldHeight - cpu.radius;

        if (puckY > halfY) {
            // Puck na metade da CPU

            boolean puckVindoProGolCpu = puck.velocity.y > 0;
            boolean puckPertoDoGolCpu = (worldHeight - puckY) < DANGER_DISTANCE_Y;

            if (puckVindoProGolCpu && puckPertoDoGolCpu) {
                // --------- DEFESA (CPU protegendo gol) ---------
                float predictedX = puck.position.x + puck.velocity.x * DEFENSE_PREDICTION;
                predictedX = clamp(predictedX, cpu.radius, worldWidth - cpu.radius);

                float targetY = worldHeight - 90f; // fica perto do gol, mas não colado
                cpu.moveTowards(predictedX, targetY, delta);

            } else {
                // --------- ATAQUE MAIS “LERDO” ---------
                // A CPU tenta atacar, mas com menos precisão (puxa um pouco pro centro)
                float predictedX = puck.position.x + puck.velocity.x * ATTACK_PREDICTION;
                predictedX = clamp(predictedX, cpu.radius, worldWidth - cpu.radius);

                // Mistura um pouco com o centro do campo para ela "errar" mais
                float centerX = worldWidth / 2f;
                float mix = 0.4f; // 0 = segue 100% o puck, 1 = vai mais pro centro
                predictedX = predictedX * (1 - mix) + centerX * mix;

                float offsetBehind = 40f; // fica um pouco acima da bola
                float targetY = puckY + offsetBehind;
                targetY = clamp(targetY, minCpuY, maxCpuY);

                cpu.moveTowards(predictedX, targetY, delta);
            }

        } else {
            // --------- POSICIONAMENTO MAIS SUAVE NO MEIO ---------
            float centerX = worldWidth / 2f;
            float targetX = centerX * 0.5f + puck.position.x * 0.5f; // meio termo entre centro e puck
            targetX = clamp(targetX, cpu.radius, worldWidth - cpu.radius);

            float targetY = halfY + 60f; // não desce tanto, menos pressão
            cpu.moveTowards(targetX, targetY, delta);
        }

        // Garante que a CPU continue na metade superior
        cpu.clamp(
                cpu.radius,
                worldWidth - cpu.radius,
                minCpuY,
                maxCpuY
        );
    }

    private float clamp(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
