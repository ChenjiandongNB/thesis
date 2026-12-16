export type BatchStatus = 'GROWING' | 'HARVESTING' | 'COMPLETED'

export interface Product {
  id: number
  name: string
  unit: string
}

export interface BatchCreateInput {
  productId: number
  plot: string
  plantedOn: string
  expectedHarvestOn: string
  plannedQuantity: number
  note: string
}

export interface ProductionBatch extends BatchCreateInput {
  id: number
  batchNo: string
  productName: string
  unit: string
  receivedQuantity: number
  status: BatchStatus
}

export interface ReceiptCreateInput {
  batchId: number
  quantity: number
  receivedOn: string
  operator: string
  note: string
}

interface BatchReference {
  batchId: number
  batchNo: string
  productId: number
  productName: string
  unit: string
}

export interface Receipt extends ReceiptCreateInput, BatchReference {
  id: number
  receiptNo: string
}

export interface InventoryLot extends BatchReference {
  plot: string
  receivedQuantity: number
  soldQuantity: number
  availableQuantity: number
}

export interface SaleCreateInput {
  batchId: number
  quantity: number
  unitPrice: number
  customer: string
  soldOn: string
  note: string
}

export interface Sale extends SaleCreateInput, BatchReference {
  id: number
  saleNo: string
  totalAmount: number
}
