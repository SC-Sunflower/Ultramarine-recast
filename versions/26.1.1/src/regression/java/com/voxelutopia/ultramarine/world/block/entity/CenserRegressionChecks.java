package com.voxelutopia.ultramarine.world.block.entity;

import static com.voxelutopia.ultramarine.Assertions.require;

public final class CenserRegressionChecks {
    private CenserRegressionChecks() {
    }

    public static int run() {
        require(!CenserBlockEntity.shouldFinishIncense(false, 0), "an idle censer needs no repeated finish operation");
        require(!CenserBlockEntity.shouldFinishIncense(true, 1), "a burning censer continues while time remains");
        require(CenserBlockEntity.shouldFinishIncense(true, 0), "a lit censer finishes when burn time expires");
        require(CenserBlockEntity.clampBurnTime(-1, true) == 0, "negative saved burn time is clamped to zero");
        require(CenserBlockEntity.clampBurnTime(1201, true) == 1200, "saved burn time is clamped to its maximum");
        require(CenserBlockEntity.clampBurnTime(600, true) == 600, "valid saved burn time is preserved");
        require(CenserBlockEntity.clampBurnTime(600, false) == 0, "an unlit censer has no remaining burn time");
        require(CenserBlockEntity.canModifyIncense(false), "incense state can change on the server");
        require(!CenserBlockEntity.canModifyIncense(true), "incense state cannot change on the client");
        return 9;
    }

}
