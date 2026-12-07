package com.example.tickclick;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MovingObjectPosition;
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
    private int queuedLeftClicks = 0;
    private static final int MAX_QUEUED_CLICKS = 2;
    private boolean leftMouseHeld = false;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onMouseInput(MouseEvent event) {
        // 우클릭(button == 1)이나 휠 등 좌클릭(button == 0) 외 입력은 무조건 통과
        if (event.button != 0) {
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) {
            leftMouseHeld = false;
            return;
        }

        // 좌클릭 뗌(릴리즈) 상태 기록 및 통과
        if (!event.buttonstate) {
            leftMouseHeld = false;
            return;
        }

        // 이미 누르고 있는 홀드 상태거나 블록을 바라보고 연속 채굴 중이면 바닐라에 맡김
        boolean lookingAtBlock = mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
        if (leftMouseHeld || lookingAtBlock) {
            leftMouseHeld = true;
            return;
        }

        // 좌클릭 최초 눌림 순간만 큐에 적립하고 바닐라 즉시 2중 발화 차단
        leftMouseHeld = true;
        event.setCanceled(true);
        if (queuedLeftClicks < MAX_QUEUED_CLICKS) {
            queuedLeftClicks++;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        if (mc.theWorld == null || mc.thePlayer == null || mc.currentScreen != null) {
            queuedLeftClicks = 0;
            leftMouseHeld = false;
            return;
        }

        // 블록 채굴 중에는 큐를 비워 채굴 진행 방해 방지
        boolean lookingAtBlock = mc.objectMouseOver != null
                && mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
        if (lookingAtBlock) {
            queuedLeftClicks = 0;
            return;
        }

        if (queuedLeftClicks > 0) {
            queuedLeftClicks--;
            int attackKeyCode = mc.gameSettings.keyBindAttack.getKeyCode();
            KeyBinding.onTick(attackKeyCode);
        }
    }
}