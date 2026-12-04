package com.geqian.dbsnap.properties;

import com.geqian.dbsnap.annotation.NameKey;
import com.geqian.dbsnap.constants.DatabaseTypes;

/**
 * @author geqian
 * @date 5:50 2026/8/11
 */
@NameKey(DatabaseTypes.H2)
public class H2DataSourceProperties extends EmbeddedDataSourceProperties {
}
