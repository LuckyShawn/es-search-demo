package com.demo.search.service;

import com.demo.search.common.SuggestResponse;

import java.util.List;

public interface SuggestService {

    SuggestResponse suggest(String prefix, List<String> indexTypes, int size);
}
