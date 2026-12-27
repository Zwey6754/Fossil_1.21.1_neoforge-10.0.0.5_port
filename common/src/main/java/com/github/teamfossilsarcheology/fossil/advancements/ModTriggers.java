package com.github.teamfossilsarcheology.fossil.advancements;

public class ModTriggers {
    // 1.21.1 freezes built-in registries before mod construction, so the trigger instances are created eagerly
    // and registered by the platform during the registry RegisterEvent.
    public static final OpenSarcophagusTrigger OPEN_SARCOPHAGUS_TRIGGER = new OpenSarcophagusTrigger();
    public static final ScarabTameTrigger SCARAB_TAME_TRIGGER = new ScarabTameTrigger();
    public static final ImplantEmbryoTrigger IMPLANT_EMBRYO_TRIGGER = new ImplantEmbryoTrigger();
    public static final IncubateEggTrigger INCUBATE_EGG_TRIGGER = new IncubateEggTrigger();
    public static final ScarabBowTrigger APEX_DEFEATED_BY_SCARAB_BOW_TRIGGER = new ScarabBowTrigger();
    public static final FriendlyPiglinTrigger FRIENDLY_PIGLIN_TRIGGER = new FriendlyPiglinTrigger();

    public static void register() {
        //
    }
}
