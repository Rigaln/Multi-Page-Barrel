package com.example.examplemod;

import net.neoforged.neoforge.common.ModConfigSpec;

final class BarrelConfig {
 static final ModConfigSpec SPEC;
 static final ModConfigSpec.IntValue PAGES;
 static {
  var builder=new ModConfigSpec.Builder();
  PAGES=builder.comment("Number of accessible barrel pages (1-10). Hidden pages remain saved. Restart the world or server after changing.")
    .worldRestart().defineInRange("pages",10,1,10);
  SPEC=builder.build();
 }
}
