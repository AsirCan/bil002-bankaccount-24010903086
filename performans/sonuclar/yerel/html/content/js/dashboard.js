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

    var data = {"OkPercent": 97.31230075849182, "KoPercent": 2.6876992415081897};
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
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.9731230075849181, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [1.0, 500, 1500, "Hesap aç (S1 yatırma hesabı)"], "isController": false}, {"data": [1.0, 500, 1500, "Hesap aç (S2 transfer A)"], "isController": false}, {"data": [0.0, 500, 1500, "KONTROL S1: son bakiye = başarılı yatırma sayısı × 1 TL"], "isController": false}, {"data": [1.0, 500, 1500, "Hesap aç (S2 transfer B)"], "isController": false}, {"data": [1.0, 500, 1500, "KONTROL S3: açılan hesap numaraları benzersiz mi (R-1.5)"], "isController": false}, {"data": [1.0, 500, 1500, "S1 bakiye sorgula"], "isController": false}, {"data": [1.0, 500, 1500, "S1 para yatır (1 TL)"], "isController": false}, {"data": [0.8968573730862208, 500, 1500, "S2 transfer A→B (10 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "S3 hesap aç"], "isController": false}, {"data": [0.0, 500, 1500, "KONTROL S2b: A + B toplamı 20.000 TL olmalı (G-5)"], "isController": false}, {"data": [0.9065911847957946, 500, 1500, "S2 transfer B→A (10 TL)"], "isController": false}, {"data": [1.0, 500, 1500, "KONTROL S2a: A hesabı bakiyesi"], "isController": false}]}, function(index, item){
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
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 18194, 489, 2.6876992415081897, 3.237715730460597, 0, 60, 3.0, 5.0, 6.0, 8.0, 197.28481273448853, 61.93233108694238, 37.48476417638958], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["Hesap aç (S1 yatırma hesabı)", 1, 0, 0.0, 33.0, 33, 33, 33.0, 33.0, 33.0, 33.0, 30.303030303030305, 10.26870265151515, 6.954308712121212], "isController": false}, {"data": ["Hesap aç (S2 transfer A)", 1, 0, 0.0, 5.0, 5, 5, 5.0, 5.0, 5.0, 5.0, 200.0, 67.96875, 46.09375], "isController": false}, {"data": ["KONTROL S1: son bakiye = başarılı yatırma sayısı × 1 TL", 1, 1, 100.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 169.921875, 75.68359375], "isController": false}, {"data": ["Hesap aç (S2 transfer B)", 1, 0, 0.0, 5.0, 5, 5, 5.0, 5.0, 5.0, 5.0, 200.0, 67.578125, 46.09375], "isController": false}, {"data": ["KONTROL S3: açılan hesap numaraları benzersiz mi (R-1.5)", 1, 0, 0.0, 60.0, 60, 60, 60.0, 60.0, 60.0, 60.0, 16.666666666666668, 0.7486979166666667, 0.0], "isController": false}, {"data": ["S1 bakiye sorgula", 6503, 0, 0.0, 2.755343687528828, 1, 10, 3.0, 4.0, 5.0, 6.0, 109.18768259511737, 37.06195536283958, 16.527432424065616], "isController": false}, {"data": ["S1 para yatır (1 TL)", 6529, 0, 0.0, 3.41323326696279, 1, 13, 3.0, 5.0, 6.0, 8.0, 109.23905768973363, 37.186398083004285, 20.90903838592558], "isController": false}, {"data": ["S2 transfer A→B (10 TL)", 2482, 256, 10.314262691377921, 3.693795326349719, 1, 16, 3.0, 6.0, 7.0, 11.0, 82.97673174645627, 20.314276043059643, 19.690767396864135], "isController": false}, {"data": ["S3 hesap aç", 200, 0, 0.0, 1.75, 0, 6, 2.0, 3.0, 3.0, 5.0, 103.84215991692628, 35.311404789719624, 23.830964434060228], "isController": false}, {"data": ["KONTROL S2b: A + B toplamı 20.000 TL olmalı (G-5)", 1, 1, 100.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 168.45703125, 75.68359375], "isController": false}, {"data": ["S2 transfer B→A (10 TL)", 2473, 231, 9.340881520420542, 3.670440760210276, 1, 16, 3.0, 6.0, 7.0, 10.0, 83.01443437395099, 20.27208034365559, 19.699714407099698], "isController": false}, {"data": ["KONTROL S2a: A hesabı bakiyesi", 1, 0, 0.0, 2.0, 2, 2, 2.0, 2.0, 2.0, 2.0, 500.0, 168.45703125, 75.68359375], "isController": false}]}, function(index, item){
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
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": [{"data": ["TUTARSIZ (G-5): S2 A=9890.0 B=9980.0 toplam=19870.0 (beklenen 20000)", 1, 0.20449897750511248, 0.005496317467296911], "isController": false}, {"data": ["500", 487, 99.59100204498978, 2.6767066065735956], "isController": false}, {"data": ["TUTARSIZ (lost update?): S1 son bakiye=3280.0 TL, başarılı yatırma=6529 (beklenen bakiye=6529 TL)", 1, 0.20449897750511248, 0.005496317467296911], "isController": false}]}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 18194, 489, "500", 487, "TUTARSIZ (G-5): S2 A=9890.0 B=9980.0 toplam=19870.0 (beklenen 20000)", 1, "TUTARSIZ (lost update?): S1 son bakiye=3280.0 TL, başarılı yatırma=6529 (beklenen bakiye=6529 TL)", 1, "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["KONTROL S1: son bakiye = başarılı yatırma sayısı × 1 TL", 1, 1, "TUTARSIZ (lost update?): S1 son bakiye=3280.0 TL, başarılı yatırma=6529 (beklenen bakiye=6529 TL)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": ["S2 transfer A→B (10 TL)", 2482, 256, "500", 256, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}, {"data": ["KONTROL S2b: A + B toplamı 20.000 TL olmalı (G-5)", 1, 1, "TUTARSIZ (G-5): S2 A=9890.0 B=9980.0 toplam=19870.0 (beklenen 20000)", 1, "", "", "", "", "", "", "", ""], "isController": false}, {"data": ["S2 transfer B→A (10 TL)", 2473, 231, "500", 231, "", "", "", "", "", "", "", ""], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
