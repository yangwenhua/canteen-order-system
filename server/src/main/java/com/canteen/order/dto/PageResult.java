package com.canteen.order.dto;

import java.util.List;

public record PageResult<T>(List<T> list, int page, int pageSize, long total) {}
