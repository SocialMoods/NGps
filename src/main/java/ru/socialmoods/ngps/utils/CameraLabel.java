package ru.socialmoods.ngps.utils;

import cn.nukkit.Player;
import cn.nukkit.block.BlockID;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.entity.data.Vector3fEntityData;
import cn.nukkit.level.GlobalBlockPalette;
import cn.nukkit.math.Vector3f;
import cn.nukkit.network.protocol.AddEntityPacket;
import cn.nukkit.network.protocol.RemoveEntityPacket;
import cn.nukkit.network.protocol.SetEntityDataPacket;
import cn.nukkit.network.protocol.SetEntityLinkPacket;

public class CameraLabel {

    private final Player owner;
    private long anchorId = -1;
    private long labelId = -1;

    public CameraLabel(Player owner) {
        this.owner = owner;
    }

    private static long flags(Object... pairs) {
        long f = 0;
        for (int i = 0; i < pairs.length; i += 2) {
            f = (boolean) pairs[i + 1] ? f | (1L << (int) pairs[i]) : f & ~(1L << (int) pairs[i]);
        }
        return f;
    }

    public void show(String text, Vector3f offset) {
        this.anchorId = this.generateUniqueId();
        this.labelId = this.generateUniqueId();

        AddEntityPacket anchor = new AddEntityPacket();
        anchor.entityUniqueId = anchor.entityRuntimeId = this.anchorId;
        anchor.type = 81; // snowball
        anchor.x = (float) this.owner.x;
        anchor.y = (float) this.owner.y;
        anchor.z = (float) this.owner.z;
        anchor.metadata = new EntityMetadata()
                .putFloat(Entity.DATA_SCALE, 0.01f)
                .putByte(Entity.DATA_RIDER_ROTATION_LOCKED, 1)
                .putLong(Entity.DATA_FLAGS, flags(
                        Entity.DATA_FLAG_INVISIBLE, true,
                        Entity.DATA_FLAG_IMMOBILE, true,
                        Entity.DATA_FLAG_HAS_COLLISION, false));
        this.owner.dataPacket(anchor);

        SetEntityLinkPacket riderLink = new SetEntityLinkPacket();
        riderLink.vehicleUniqueId = this.owner.getId();
        riderLink.riderUniqueId = this.anchorId;
        riderLink.type = SetEntityLinkPacket.TYPE_RIDE;
        riderLink.immediate = 1;
        this.owner.dataPacket(riderLink);

        AddEntityPacket label = new AddEntityPacket();
        label.entityUniqueId = label.entityRuntimeId = this.labelId;
        label.type = 66; // falling_block
        label.x = (float) this.owner.x;
        label.y = (float) this.owner.y;
        label.z = (float) this.owner.z;
        label.metadata = new EntityMetadata()
                .putFloat(Entity.DATA_SCALE, 0.01f)
                .putString(Entity.DATA_NAMETAG, text)
                .putByte(Entity.DATA_ALWAYS_SHOW_NAMETAG, 1)
                .putInt(Entity.DATA_VARIANT, GlobalBlockPalette.getOrCreateRuntimeId(this.owner.protocol, BlockID.AIR))
                .putLong(Entity.DATA_FLAGS, flags(
                        Entity.DATA_FLAG_IMMOBILE, true,
                        Entity.DATA_FLAG_CAN_SHOW_NAMETAG, true,
                        Entity.DATA_FLAG_HAS_COLLISION, false))
                .put(new Vector3fEntityData(Entity.DATA_RIDER_SEAT_POSITION, offset));
        this.owner.dataPacket(label);

        SetEntityLinkPacket passengerLink = new SetEntityLinkPacket();
        passengerLink.vehicleUniqueId = this.anchorId;
        passengerLink.riderUniqueId = this.labelId;
        passengerLink.type = SetEntityLinkPacket.TYPE_PASSENGER;
        passengerLink.immediate = 1;
        this.owner.dataPacket(passengerLink);
    }

    private long generateUniqueId() {
        return java.util.concurrent.ThreadLocalRandom.current().nextLong(Long.MAX_VALUE);
    }

    public boolean isShown() {
        return this.labelId != -1;
    }

    public void update(String text, Vector3f offset) {
        SetEntityDataPacket pk = new SetEntityDataPacket();
        pk.eid = this.labelId;
        pk.metadata = new EntityMetadata()
                .putString(Entity.DATA_NAMETAG, text)
                .put(new Vector3fEntityData(Entity.DATA_RIDER_SEAT_POSITION, offset));
        this.owner.dataPacket(pk);
    }

    public void hide() {
        if (this.anchorId == -1) return;
        RemoveEntityPacket a = new RemoveEntityPacket();
        a.eid = this.labelId;
        RemoveEntityPacket b = new RemoveEntityPacket();
        b.eid = this.anchorId;
        this.owner.dataPacket(a);
        this.owner.dataPacket(b);
        this.anchorId = this.labelId = -1;
    }
}
