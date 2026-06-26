package com.praveet.portal.controller;

import com.praveet.portal.domain.OrderStatus;
import com.praveet.portal.dto.OrderResponse;

import java.util.List;

record OrderView(OrderResponse order, String formattedCreatedAt, List<OrderStatus> nextStatuses) {}
