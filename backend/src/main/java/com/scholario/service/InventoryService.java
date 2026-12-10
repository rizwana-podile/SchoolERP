package com.scholario.service;

import com.scholario.entity.*;
import java.util.List;

public interface InventoryService {
    List<Supplier> listSuppliers();
    Supplier createSupplier(Supplier s);
    List<InventoryItem> listInventoryItems();
    InventoryItem createInventoryItem(InventoryItem item);
    InventoryItem adjustInventoryStock(Long itemId, int delta);
    List<PurchaseOrder> listPurchaseOrders();
    PurchaseOrder createPurchaseOrder(PurchaseOrder po);
    PurchaseOrder receivePurchaseOrder(Long poId);
    List<Asset> listAssets();
    Asset createAsset(Asset a);
}
