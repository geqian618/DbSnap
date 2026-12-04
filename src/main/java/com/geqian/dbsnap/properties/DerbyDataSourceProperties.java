package com.geqian.dbsnap.properties;

import com.geqian.dbsnap.annotation.NameKey;
import com.geqian.dbsnap.constants.DatabaseTypes;

/**
 * @author geqian
 * @date 5:50 2026/8/11
 */
@NameKey(DatabaseTypes.DERBY)
public class DerbyDataSourceProperties extends EmbeddedDataSourceProperties {
}
