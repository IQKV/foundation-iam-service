package com.iqkv.foundation.iamservice.locale;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class LocaleServiceImpl implements LocaleService {

  private final LocaleMapper localeMapper;

  public LocaleServiceImpl(final LocaleMapper localeMapper) {
    this.localeMapper = localeMapper;
  }

  @Override
  public List<Locale> getAllActiveLocales() {
    return localeMapper.findAllActive();
  }
}
