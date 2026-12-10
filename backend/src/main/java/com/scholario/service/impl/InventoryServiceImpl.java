package com.scholario.service.impl;

import com.scholario.entity.*;
import com.scholario.exception.GlobalExceptionHandler.AppException;
import com.scholario.repository.*;
import com.scholario.security.TenantAccessHelper;
import com.scholario.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final SupplierRepository supplierRepo;
    private final InventoryItemRepository invItemRepo;
    private final PurchaseOrderRepository poRepo;
    private final AssetRepository assetRepo;
    private final TenantAccessHelper tenant;

    @Override public List<Supplier> listSuppliers() { return supplierRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Supplier createSupplier(Supplier s) { s.setSchoolId(tenant.current().getSchoolId()); return supplierRepo.save(s); }
    @Override public List<InventoryItem> listInventoryItems() { return invItemRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public InventoryItem createInventoryItem(InventoryItem item) { item.setSchoolId(tenant.current().getSchoolId()); return invItemRepo.save(item); }

    @Override
    @Transactional
    public InventoryItem adjustInventoryStock(Long itemId, int delta) {
        InventoryItem item = invItemRepo.findById(itemId).orElseThrow(() -> AppException.notFound("Inventory item not found"));
        tenant.assertSchoolMatch(item.getSchoolId());
        int next = item.getQuantity() + delta;
        if (next < 0) throw AppException.badRequest("Insufficient stock quantity");
        item.setQuantity(next);
        return invItemRepo.save(item);
    }

    @Override public List<PurchaseOrder> listPurchaseOrders() { return poRepo.findBySchoolIdOrderByOrderedAtDesc(tenant.current().getSchoolId()); }
    @Override @Transactional public PurchaseOrder createPurchaseOrder(PurchaseOrder po) {
        po.setSchoolId(tenant.current().getSchoolId());
        po.setPoNumber("PO-" + (System.currentTimeMillis() % 1000000));
        return poRepo.save(po);
    }

    @Override
    @Transactional
    public PurchaseOrder receivePurchaseOrder(Long poId) {
        PurchaseOrder po = poRepo.findById(poId).orElseThrow(() -> AppException.notFound("PO not found"));
        tenant.assertSchoolMatch(po.getSchoolId());
        if (!"RECEIVED".equals(po.getStatus())) {
            po.setStatus("RECEIVED");
            InventoryItem item = invItemRepo.findById(po.getItemId()).orElseThrow();
            item.setQuantity(item.getQuantity() + po.getQuantity());
            invItemRepo.save(item);
        }
        return poRepo.save(po);
    }

    @Override public List<Asset> listAssets() { return assetRepo.findBySchoolIdOrderByNameAsc(tenant.current().getSchoolId()); }
    @Override @Transactional public Asset createAsset(Asset a) { a.setSchoolId(tenant.current().getSchoolId()); return assetRepo.save(a); }
}
