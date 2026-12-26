package com.gtextras.gt.energy;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;

import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.network.chat.Component;

import java.util.function.LongSupplier;

/** A dynamo hatch that gives out Forge Energy. */
public final class ForgeEnergyDynamoMachine extends TieredIOPartMachine {

    private final ForgeEnergyContainer container;

    public ForgeEnergyDynamoMachine(IMachineBlockEntity holder, int tier, int amperage) {
        super(holder, tier, IO.OUT);
        this.container = new ForgeEnergyContainer(this, tier, amperage);
    }

    ForgeEnergyContainer container() {
        return container;
    }

    /** Two machines on one dynamo would get twice what it can carry. */
    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public Widget createUIWidget() {
        WidgetGroup group = new WidgetGroup(0, 0, 176, 56);
        WidgetGroup screen = new WidgetGroup(4, 4, 168, 48);
        screen.setBackground(GuiTextures.DISPLAY);
        line(screen, 5, "gtextras.fe.stored", container::stored);
        line(screen, 19, "gtextras.fe.sent", container::sent);
        screen.addWidget(new LabelWidget(5, 33, () -> Component.translatable("gtextras.fe.most", String.format("%,d", container.rate())).getString()));
        group.addWidget(screen);
        group.setBackground(GuiTextures.BACKGROUND_INVERSE);
        return group;
    }

    private static void line(WidgetGroup group, int y, String key, LongSupplier amount) {
        group.addWidget(new AmountLabel(5, y, key, amount));
    }

    /** A line of text whose number comes from the server. */
    private static final class AmountLabel extends LabelWidget {

        private final LongSupplier source;
        private long value;

        AmountLabel(int x, int y, String key, LongSupplier source) {
            super(x, y, "");
            this.source = source;
            setTextProvider(() -> Component.translatable(key, String.format("%,d", value)).getString());
        }

        @Override
        public void writeInitialData(net.minecraft.network.FriendlyByteBuf buffer) {
            super.writeInitialData(buffer);
            value = source.getAsLong();
            buffer.writeLong(value);
        }

        @Override
        public void readInitialData(net.minecraft.network.FriendlyByteBuf buffer) {
            super.readInitialData(buffer);
            value = buffer.readLong();
        }

        @Override
        public void detectAndSendChanges() {
            if (source.getAsLong() == value) return;
            value = source.getAsLong();
            writeUpdateInfo(-7, buffer -> buffer.writeLong(value));
        }

        @Override
        public void readUpdateInfo(int id, net.minecraft.network.FriendlyByteBuf buffer) {
            if (id == -7) value = buffer.readLong();
            else super.readUpdateInfo(id, buffer);
        }
    }
}
