package com.example.dbseeding.data.inventoryData;

import java.util.UUID;

public record ItemIncludesIdData(
        UUID itemId,
        UUID includedItemId
) {}
