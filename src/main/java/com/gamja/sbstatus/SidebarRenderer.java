package com.gamja.sbstatus;

import com.gamja.sbstatus.util.EasingUtils;
import com.gamja.sbstatus.util.FloatDrawContext;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.scores.DisplaySlot;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class SidebarRenderer implements PreparableReloadListener {
    public int scoreboardPos = -1;
    public int scoreboardHeight = 0;

    private final HashMap<Holder<MobEffect>, EffectElement> effectsForRender = new HashMap<>();

    private static class EffectElement {
        MobEffectInstance effectInstance;
        public int startDuration = -1;
        public boolean activeNow = false;

        public float alpha = 0.0F;
        public long animStart = -1L;
    }

    @Override
    public CompletableFuture<Void> reload(SharedState sharedState, Executor executor, PreparationBarrier preparationBarrier, Executor executor2) {
        return preparationBarrier.wait(Unit.INSTANCE).thenRunAsync(() -> onResourceReload(sharedState.resourceManager()), executor2);
    }

    public void onResourceReload(ResourceManager resourceManager) {
    }

    public void onRender(GuiGraphics drawContext, DeltaTracker deltaTracker) {
        Minecraft minecraft = Constants.getMinecraft();

        if (minecraft.level == null || minecraft.player == null) {
            return;
        }

        Collection<MobEffectInstance> activeEffects = minecraft.player.getActiveEffects();

        if (activeEffects.isEmpty() && effectsForRender.isEmpty()) {
            scoreboardPos = -1;
            return;
        }

        for (MobEffectInstance instance : activeEffects) {
            Holder<MobEffect> key = instance.getEffect();
            EffectElement element = effectsForRender.computeIfAbsent(key, k -> {
                EffectElement element2 = new EffectElement();
                element2.startDuration = instance.getDuration();
                element2.activeNow = true;
                element2.animStart = System.currentTimeMillis();

                return element2;
            });
            element.effectInstance = instance;
        }

        int scrWidth = minecraft.getWindow().getGuiScaledWidth();
        int scrHeight = minecraft.getWindow().getGuiScaledHeight();

        int itemWidth = 100;
        int itemHeight = 20;
        int iconSize = 18;
        int iconSpacing = 4;

        int statusHeight = effectsForRender.size() * itemHeight;
        int totalHeight = statusHeight + scoreboardHeight;
        int baseY = (scrHeight / 2) - (totalHeight / 2);

        if (minecraft.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR) == null) {
            scoreboardHeight = 0;
        }
        scoreboardPos = baseY + statusHeight + scoreboardHeight + 15;

        Set<Holder<MobEffect>> activeKeys = new HashSet<>(activeEffects.size());
        for (MobEffectInstance effect : activeEffects) {
            activeKeys.add(effect.getEffect());
        }

        int count = 0;
        Iterator<Map.Entry<Holder<MobEffect>, EffectElement>> effects = effectsForRender.entrySet().iterator();
        while (effects.hasNext()) {
            Map.Entry<Holder<MobEffect>, EffectElement> mapEntry = effects.next();

            Holder<MobEffect> key = mapEntry.getKey();
            EffectElement element = mapEntry.getValue();

            if (element.activeNow && !activeKeys.contains(key)) {
                element.activeNow = false;
                element.animStart = System.currentTimeMillis();
            }

            long timeSpent = System.currentTimeMillis() - element.animStart;
            long duration = 500L;
            if (element.activeNow) {
                element.alpha = EasingUtils.easeOutExpo(0.0F, 1.0F, timeSpent, duration);
            } else {
                element.alpha = EasingUtils.easeInExpo(1.0F, 0.0F, timeSpent, duration);

                if (timeSpent > duration) {
                    effects.remove();
                    continue;
                }
            }

            float itemX = Mth.lerp(element.alpha, scrWidth, scrWidth - itemWidth);
            float itemY = baseY + (count * itemHeight);

            MobEffectInstance effectInstance = element.effectInstance;

            if (!effectInstance.isInfiniteDuration()) {
                float delta = deltaTracker.getGameTimeDeltaPartialTick(false);
                float smoothDuration = effectInstance.getDuration() - delta;
                float percentage = Mth.clamp(smoothDuration / element.startDuration, 0.0F, 1.0F);
                float progressWidth = itemWidth * (1.0F - percentage);

                FloatDrawContext.fill(drawContext, RenderPipelines.GUI, itemX, itemY + 19, itemWidth, 1, ARGB.black(element.alpha));
                FloatDrawContext.fill(drawContext, RenderPipelines.GUI, itemX + progressWidth, itemY + 19, itemX + itemWidth - progressWidth, 1, ARGB.colorFromFloat(element.alpha, 0.0F, 1.0F, 0.0F));
            }

            int color = ARGB.white(element.alpha);

            Component nameText = getEffectName(effectInstance);
            FloatDrawContext.drawString(drawContext, nameText, itemX + (iconSize + iconSpacing), itemY, color, true);

            Component durationText = MobEffectUtil.formatDuration(effectInstance, 1.0F, minecraft.level.tickRateManager().tickrate());
            FloatDrawContext.drawString(drawContext, durationText, itemX + (iconSize + iconSpacing), itemY + 10, color, true);

            Identifier effectIcon = Gui.getMobEffectSprite(effectInstance.getEffect());
            FloatDrawContext.blitSprite(drawContext, RenderPipelines.GUI_TEXTURED, effectIcon, itemX, itemY, iconSize, iconSize, color);

            count++;

        }

    }

    /**
     *  from net.minecraft.client.gui.screens.inventory.EffectsInInventory
     */
    private Component getEffectName(MobEffectInstance mobEffectInstance) {
        MutableComponent mutableComponent = mobEffectInstance.getEffect().value().getDisplayName().copy();
        if (mobEffectInstance.getAmplifier() >= 1 && mobEffectInstance.getAmplifier() <= 9) {
            MutableComponent var10000 = mutableComponent.append(CommonComponents.SPACE);
            int var10001 = mobEffectInstance.getAmplifier();
            var10000.append(Component.translatable("enchantment.level." + (var10001 + 1)));
        }

        return mutableComponent;
    }

}
