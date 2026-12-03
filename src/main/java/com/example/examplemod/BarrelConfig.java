package com.example.examplemod;

import net.neoforged.neoforge.common.ModConfigSpec;

final class BarrelConfig {
 static final ModConfigSpec SPEC;
 static final ModConfigSpec.IntValue PAGES;
 static {
  var builder=new ModConfigSpec.Builder();
  PAGES=builder.comment("Number of barrel pages (1-10). WARNING: Items in removed pages are permanently deleted when their barrel loads. Back up the world and restart it after changing.")
    .worldRestart().defineInRange("pages",10,1,10);
  SPEC=builder.build();
 }
}
