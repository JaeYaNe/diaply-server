package com.diaply.ad.service;

import com.diaply.ad.entity.AdConfig;
import com.diaply.ad.repository.AdConfigRepository;
import com.diaply.common.exception.CustomException;
import com.diaply.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdConfigServiceImpl implements AdConfigService {

  private final AdConfigRepository repo;

  @Override
  @Cacheable("adConfig")
  public List<AdConfig> findAll() {
    return repo.findAll();
  }

  @Override
  @Transactional
  @CacheEvict(value = "adConfig", allEntries = true)
  public void update(String key, String val) {
    AdConfig config = repo.findById(key)
        .orElseThrow(() -> new CustomException(ErrorCode.RESOURCE_NOT_FOUND));
    config.setConfigVal(val);
  }

  @Override
  public Map<String, Boolean> getEnabledMap() {
    return repo.findAll().stream()
        .collect(Collectors.toMap(
            AdConfig::getConfigKey,
            c -> "Y".equalsIgnoreCase(c.getConfigVal())
        ));
  }

  @Override
  public String getVal(String key) {
    return repo.findById(key)
        .map(AdConfig::getConfigVal)
        .orElse(null);
  }
}
