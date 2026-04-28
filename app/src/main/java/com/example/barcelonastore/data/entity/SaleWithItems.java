package com.example.barcelonastore.data.entity;

import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.List;

public class SaleWithItems {
    @Embedded
    public Sale sale;

    @Relation(
        parentColumn = "id",
        entityColumn = "saleId"
    )
    public List<SaleItem> items;
}
