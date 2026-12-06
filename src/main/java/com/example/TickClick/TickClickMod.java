package com.example.tickclick;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod(modid = TickClickMod.MODID, version = TickClickMod.VERSION)
public class TickClickMod {
    public static final String MODID = "tickclick";
    public static final String VERSION = "1.0";

    private static final Minecraft mc = Minecraft.getMinecraft();

    // 대기 중인 좌클릭 횟수
    private int queuedLeftClicks = 0;
    // 입력이 너무 오래 밀리지 않도록 최대 이월 개수 제한 (2면 현재 틱 + 다음 틱까지 분산)
    private static final int MAX_QUEUED_CLICKS = 2;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    // 1. 마우스 클릭이 발생할 때마다 카운트 적립 (한 틱에 2번 눌려도 모두 감지)
    @SubscribeEvent
    public void onMouseInput(MouseEvent event) {
        if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) {
            return;
        }

        // button == 0 (좌클릭), buttonstate == true (눌림 순간)
        if (event.button == 0 && event.buttonstate) {
            // 바닐라가 즉시 클릭을 처리하지 않도록 막고 틱 큐로 넘김
            event.setCanceled(true);

            if (queuedLeftClicks < MAX_QUEUED_CLICKS) {
                queuedLeftClicks++;
            }
        }
    }

    // 2. 매 틱(20TPS)마다 큐에서 최대 1회만 꺼내 실행
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) {
            queuedLeftClicks = 0;
            return;
        }

        if (queuedLeftClicks > 0) {
            queuedLeftClicks--;
            triggerSingleTickLeftClick();
        }
    }

    private void triggerSingleTickLeftClick() {
        int attackKeyCode = mc.gameSettings.keyBindAttack.getKeyCode();
        // 마인크래프트 내부 공격 키 입력을 1틱 분량만 정상 트리거
        KeyBinding.onTick(attackKeyCode);
    }
}