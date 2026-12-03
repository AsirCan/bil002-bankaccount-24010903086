/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 99.83069977426636, "KoPercent": 0.16930022573363432};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.8299943566591422, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.5, 500, 1500, "Hesap aç (S1 yatırma hesabı)"], "isController": false}, {"data": [0.5, 500, 1500, "Hesap aç (S2 transfer A)"], "isController": false}, {"data": [0.0, 500, 1500, "KONTROL S1: son bakiye = başarılı yatırma sayısı × 1 TL"], "isController": false}, {"data": [1.0, 500, 1500, "Hesap aç (S2 transfer B)"], "isController": false}, {"data": [1.0, 500, 1500, "KONTROL S3: açılan hesap numaraları benzersiz mi (R-1.5)"], "isController": false}, {"data": [0.8344062947067239, 500, 1500, "S1 bakiye sorgula"], "isController": false}, {"data": [0.8457746478873239, 500, 1500, "S1 para yatır (1 TL)"], "isController": false}, {"data": [0.7660377358490567, 500, 1500, "S2 transfer A→B (10 TL)"], "isController": false}, {"data": [0.84, 500, 1500, "S3 hesap aç"], "isController": false}, {"data": [0.0, 500, 1500, "KONTROL S2b: A + B toplamı 20.000 TL olmalı (G-5)"], "isController": false}, {"data": [0.7854330708661418, 500, 1500, "S2 transfer B→A (10 TL)"], "isController": false}, {"data": [0.5, 500, 1500, "KONTROL S2a: A hesabı bakiyesi"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 3544, 6, 0.16930022573363432, 840.0135440180582, 37, 10438, 340.0, 1378.5, 3320.75, 7366.200000000001, 28.04174612091816, 24.020974129728682, 5.9382291205106705], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["Hesap aç (S1 yatırma hesabı)", 1, 0, 0.0, 588.0, 588, 588, 588.0, 588.0, 588.0, 588.0, 1.7006802721088434, 1.504703443877551, 0.43679581207483], "isController": false}, {"data": ["Hesap aç (S2 transfer A)", 1, 0, 0.0, 528.0, 528, 528, 528.0, 528.0, 528.0, 528.0, 1.893939393939394, 1.6701438210227273, 0.48828125], "isController": false}, {"data": ["KONTROL S1: son bakiye = başarılı yatırma sayısı × 1 TL", 1, 1, 100.0, 341.0, 341, 341, 341.0, 341.0, 341.0, 341.0, 2.932551319648094, 2.5573909457478003, 0.524078995601173], "isController": false}, {"data": ["Hesap aç (S2 transfer B)", 1, 0, 0.0, 393.0, 393, 393, 393.0, 393.0, 393.0, 393.0, 2.544529262086514, 2.228947996183206, 0.6560114503816794], "isController": false}, {"data": ["KONTROL S3: açılan hesap numaraları benzersiz mi (R-1.5)", 1, 0, 0.0, 37.0, 37, 37, 37.0, 37.0, 37.0, 37.0, 27.027027027027028, 1.2141047297297298, 0.0], "isController": false}, {"data": ["S1 bakiye sorgula", 1398, 0, 0.0, 831.167381974249, 242, 10415, 340.0, 1380.0, 3317.05, 7361.01, 21.12452590700978, 18.38459070286647, 3.775183829084755], "isController": false}, {"data": ["S1 para yatır (1 TL)", 1420, 0, 0.0, 778.9612676056332, 245, 10366, 340.0, 1362.9, 3308.95, 7380.589999999999, 20.85597626531152, 18.205189828856152, 4.562244808036895], "isController": false}, {"data": ["S2 transfer A→B (10 TL)", 265, 3, 1.1320754716981132, 1008.8603773584902, 260, 10438, 347.0, 3272.2, 3337.3999999999996, 10351.139999999998, 7.96489435243906, 6.121809111162874, 2.107896845225572], "isController": false}, {"data": ["S3 hesap aç", 200, 0, 0.0, 930.4049999999999, 263, 10382, 335.0, 3095.7000000000107, 3370.45, 10363.050000000001, 9.574875526618154, 8.414389392234776, 2.4591721323247797], "isController": false}, {"data": ["KONTROL S2b: A + B toplamı 20.000 TL olmalı (G-5)", 1, 1, 100.0, 454.0, 454, 454, 454.0, 454.0, 454.0, 454.0, 2.2026431718061676, 1.9079536068281937, 0.3936364262114537], "isController": false}, {"data": ["S2 transfer B→A (10 TL)", 254, 1, 0.3937007874015748, 991.2952755905513, 254, 10341, 343.0, 3300.0, 3346.5, 7383.75, 8.23953028189574, 6.322835906834917, 2.1805788148376424], "isController": false}, {"data": ["KONTROL S2a: A hesabı bakiyesi", 1, 0, 0.0, 1352.0, 1352, 1352, 1352.0, 1352.0, 1352.0, 1352.0, 0.7396449704142012, 0.6450224204881656, 0.13218264607988164], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["TUTARSIZ (lost update?): S1 son bakiye=1359.0 TL, başarılı yatırma=1420 (beklenen bakiye=1420 TL)", 1, 16.666666666666668, 0.028216704288939052], "isController": false}, {"data": ["500/Internal Server Error", 4, 66.66666666666667, 0.11286681715575621], "isController": false}, {"data": ["TUTARSIZ (G-5): S2 A=9950.0 B=10030.0 toplam=19980.0 (beklenen 20000)", 1, 16.666666666666668, 0.028216704288939052], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 3544, 6, "500/Internal Server Error", 4, "TUTARSIZ (lost update?): S1 son bakiye=1359.0 TL, başarılı yatırma=1420 (beklenen bakiye=1420 TL)", 1, "TUTARSIZ (G-5): S2 A=9950.0 B=10030.0 toplam=19980.0 (beklenen 20000)", 1, "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["KONTROL S1: son bakiye = başarılı yatırma sayısı × 1 TL", 1, 1, "TUTARSIZ (lost update?): S1 son bakiye=1359.0 TL, başarılı yatırma=1420 (beklenen bakiye=1420 TL)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["S2 transfer A→B (10 TL)", 265, 3, "500/Internal Server Error", 3, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["KONTROL S2b: A + B toplamı 20.000 TL olmalı (G-5)", 1, 1, "TUTARSIZ (G-5): S2 A=9950.0 B=10030.0 toplam=19980.0 (beklenen 20000)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["S2 transfer B→A (10 TL)", 254, 1, "500/Internal Server Error", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
