package com.iqkv.foundation.iamservice.locale;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LocaleMapper {

  List<Locale> findAllActive();

}
