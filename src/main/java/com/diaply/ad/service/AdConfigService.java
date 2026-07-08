package com.diaply.ad.service;

import com.diaply.ad.entity.AdConfig;

import java.util.List;
import java.util.Map;

public interface AdConfigService {
  List<AdConfig> findAll();
  void update(String key, String val);
  Map<String, Boolean> getEnabledMap();
  String getVal(String key);
}
