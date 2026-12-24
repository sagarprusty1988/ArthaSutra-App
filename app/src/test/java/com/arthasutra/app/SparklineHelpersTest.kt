package com.arthasutra.app

import com.arthasutra.app.ui.cleanAssetTypeLabel
import com.arthasutra.app.ui.cleanItemDisplayName
import com.arthasutra.app.ui.toDoubleList
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SparklineHelpersTest {

    @Test
    fun cleanItemDisplayNamePrefersHumanReadableFundAndStockNames() {
        val mf = JSONObject()
            .put("symbol", "INF879O01027")
            .put("name", "Parag Parikh Flexi Cap Direct Growth")
        assertEquals("Parag Parikh Flexi Cap Direct Growth", cleanItemDisplayName(mf))

        val schemeOnly = JSONObject()
            .put("symbol", "122639")
            .put("name", "122639")
            .put("scheme_name", "HDFC Nifty 50 Index Direct")
        assertEquals("HDFC Nifty 50 Index Direct", cleanItemDisplayName(schemeOnly))

        val kiteEq = JSONObject()
            .put("tradingsymbol", "INFY")
        assertEquals("INFY", cleanItemDisplayName(kiteEq))

        val kiteMf = JSONObject()
            .put("fund", "Axis Bluechip Fund")
        assertEquals("Axis Bluechip Fund", cleanItemDisplayName(kiteMf))
    }

    @Test
    fun cleanAssetTypeLabelFormatsFundsEtfsAndStocks() {
        assertEquals("Mutual Fund", cleanAssetTypeLabel(JSONObject().put("symbol", "INF879O01027")))
        assertEquals("Mutual Fund", cleanAssetTypeLabel(JSONObject().put("symbol", "122639")))
        assertEquals("Mutual Fund", cleanAssetTypeLabel(JSONObject().put("assetType", "MF").put("symbol", "PPFAS")))
        assertEquals("ETF • NSE", cleanAssetTypeLabel(JSONObject().put("assetType", "ETF").put("exchange", "NSE").put("symbol", "NIFTYBEES")))
        assertEquals("BSE", cleanAssetTypeLabel(JSONObject().put("assetType", "EQ").put("exchange", "BSE").put("symbol", "TCS")))
    }

    @Test
    fun toDoubleListFiltersInvalidValuesAndNullArray() {
        assertEquals(emptyList<Double>(), (null as JSONArray?).toDoubleList())
        val arr = JSONArray().put(100.5).put("bad").put(105.25).put(JSONObject.NULL).put(110.0)
        assertEquals(listOf(100.5, 105.25, 110.0), arr.toDoubleList())
    }
}
