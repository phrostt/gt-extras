package com.gtextras.gt.blood;

import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredPartMachine;
import com.gtextras.gt.blood.OrbBloodContainer;
import com.gtextras.gt.blood.OrbNetworks;
import com.gtextras.gt.trait.HatchUI;
import com.lowdragmc.lowdraglib.gui.modular.IUIHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.SlotWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.side.item.IItemTransfer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.core.data.Binding;
import wayoftime.bloodmagic.core.data.SoulNetwork;

public class OrbHolderHatchMachine
extends TieredPartMachine
implements IUIMachine {
    private final OrbBloodContainer container;

    public OrbHolderHatchMachine(IMachineBlockEntity holder, int tier) {
        super(holder, tier);
        this.container = new OrbBloodContainer((MetaMachine)this, tier);
    }

    public OrbBloodContainer container() {
        return this.container;
    }

    private String ownerLine() {
        ItemStack orb = this.container.orb();
        if (orb.isEmpty()) {
            return "No orb inserted";
        }
        Binding binding = OrbNetworks.binding(orb);
        return binding == null ? "Orb is not bound" : "Orb owner: " + binding.getOwnerName();
    }

    private String networkLine() {
        SoulNetwork network = OrbNetworks.network(this.container.orb());
        if (network == null) {
            return "";
        }
        return String.format("Soul network: %,d / %,d LP", network.getCurrentEssence(), OrbNetworks.capacity(this.container.orb()));
    }

    public ModularUI createUI(Player player) {
        HatchUI.Panel panel = HatchUI.start(this.container, "Blood", -5236712);
        int y = panel.y;
        LabelWidget owner = new LabelWidget(34, y + 2, this::ownerLine);
        owner.setColor(-12566464);
        LabelWidget network = new LabelWidget(34, y + 11, this::networkLine);
        network.setColor(-12566464);
        panel.group.addWidget((Widget)new SlotWidget((IItemTransfer)this.container.orbSlot(), 0, 8, y, true, true).setBackgroundTexture((IGuiTexture)GuiTextures.SLOT));
        panel.group.addWidget((Widget)owner);
        panel.group.addWidget((Widget)network);
        int invY = panel.y = y + 24;
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                panel.group.addWidget((Widget)new SlotWidget((Container)player.getInventory(), col + (row + 1) * 9, 47 + col * 18, invY + row * 18, true, true).setLocationInfo(true, false));
            }
        }
        for (int col = 0; col < 9; ++col) {
            panel.group.addWidget((Widget)new SlotWidget((Container)player.getInventory(), col, 47 + col * 18, invY + 58, true, true).setLocationInfo(true, true));
        }
        panel.y = invY + 78;
        return HatchUI.finish((IUIHolder)this, player, panel);
    }
}

