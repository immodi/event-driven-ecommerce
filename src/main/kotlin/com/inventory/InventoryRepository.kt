package com.inventory

import org.springframework.data.jpa.repository.JpaRepository

interface InventoryRepository : JpaRepository<InventoryItem, Long>
