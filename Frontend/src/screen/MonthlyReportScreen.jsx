import React, { useState, useEffect, useLayoutEffect } from 'react';
import {
  StyleSheet,
  View,
  Text,
  ScrollView,
  TouchableOpacity,
  ActivityIndicator,
  Alert,
  Platform,
  PermissionsAndroid,
  TextInput,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import Share from 'react-native-share';
import { getMonthlyReport } from '../api/api';
import RNPrint from 'react-native-print';

const MonthlyReportScreen = ({ navigation }) => {
  const [reportData, setReportData] = useState([]);
  const [filteredData, setFilteredData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedMonth, setSelectedMonth] = useState(new Date().getMonth() + 1);
  const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
  const [showMonthPicker, setShowMonthPicker] = useState(false);
  const [sortBy, setSortBy] = useState('name'); // name, department, leaves

  useLayoutEffect(() => {
    navigation.setOptions({
      headerRight: () => (
        <TouchableOpacity style={{ marginRight: 16 }} onPress={handleDownload}>
          <MaterialIcons name="download" size={24} color="#007AFF" />
        </TouchableOpacity>
      ),
    });
  }, [navigation, handleDownload]);

  const months = [
    'January',
    'February',
    'March',
    'April',
    'May',
    'June',
    'July',
    'August',
    'September',
    'October',
    'November',
    'December',
  ];

  const years = Array.from(
    { length: 5 },
    (_, i) => new Date().getFullYear() - 2 + i,
  );

  useEffect(() => {
    fetchReport();
  }, [selectedMonth, selectedYear]);

  useEffect(() => {
    filterAndSortData();
  }, [reportData, searchQuery, sortBy]);

  const fetchReport = async () => {
    try {
      setLoading(true);
      const response = await getMonthlyReport(selectedMonth, selectedYear);
      const data = response || [];
      setReportData(data);
    } catch (error) {
      console.error('Error fetching report:', error);
      Alert.alert('Error', 'Failed to load monthly report');
    } finally {
      setLoading(false);
    }
  };

  const filterAndSortData = () => {
    let filtered = [...reportData];

    // Apply search filter
    if (searchQuery) {
      filtered = filtered.filter(
        emp =>
          emp.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
          emp.department.toLowerCase().includes(searchQuery.toLowerCase()),
      );
    }

    // Apply sorting
    filtered.sort((a, b) => {
      switch (sortBy) {
        case 'name':
          return a.name.localeCompare(b.name);
        case 'department':
          return a.department.localeCompare(b.department);
        case 'leaves':
          return b.totalPaidLeaves - a.totalPaidLeaves;
        default:
          return 0;
      }
    });

    setFilteredData(filtered);
  };
  const handleDownload = async () => {
    try {
      const html = generatePDFHTML();
      await RNPrint.print({
        html,
      });
    } catch (error) {
      console.log('Print error : ', error);
      Alert.alert('Error', 'Failed to print request');
    }
  };

  const generatePDFHTML = () => {
    const tableRows = reportData
      .map(
        (emp, index) => `
      <tr style="${index % 2 === 0 ? 'background: #F9F9F9;' : ''}">
        <td style="padding: 12px; text-align: center; border-bottom: 1px solid #E0E0E0;">${
          index + 1
        }</td>
        <td style="padding: 12px; border-bottom: 1px solid #E0E0E0;">${
          emp.name
        }</td>
        <td style="padding: 12px; border-bottom: 1px solid #E0E0E0;">${
          emp.department
        }</td>
        <td style="padding: 12px; text-align: center; border-bottom: 1px solid #E0E0E0; color: #4CAF50; font-weight: 600;">${
          emp.casualLeaves
        }</td>
        <td style="padding: 12px; text-align: center; border-bottom: 1px solid #E0E0E0; color: #2196F3; font-weight: 600;">${
          emp.sickLeaves
        }</td>
        <td style="padding: 12px; text-align: center; border-bottom: 1px solid #E0E0E0; color: #F44336; font-weight: 600;">${
          emp.unpaidLeaves
        }</td>
        <td style="padding: 12px; text-align: center; border-bottom: 1px solid #E0E0E0; background: #E8F5E9; font-weight: 700;">${
          emp.totalPaidLeaves
        }</td>
      </tr>
    `,
      )
      .join('');

    const totalCasual = reportData.reduce(
      (sum, emp) => sum + emp.casualLeaves,
      0,
    );
    const totalSick = reportData.reduce((sum, emp) => sum + emp.sickLeaves, 0);
    const totalUnpaid = reportData.reduce(
      (sum, emp) => sum + emp.unpaidLeaves,
      0,
    );
    const totalPaid = reportData.reduce(
      (sum, emp) => sum + emp.totalPaidLeaves,
      0,
    );

    return `
      <!DOCTYPE html>
      <html>
      <head>
        <meta charset="utf-8">
        <title>Monthly Leave Report</title>
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; }
          body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif;
            padding: 30px;
            color: #333;
          }
          .header {
            text-align: center;
            margin-bottom: 30px;
            padding-bottom: 20px;
            border-bottom: 3px solid #007AFF;
          }
          .header h1 {
            font-size: 28px;
            color: #333;
            margin-bottom: 8px;
          }
          .header .period {
            font-size: 18px;
            color: #007AFF;
            font-weight: 600;
            margin-bottom: 4px;
          }
          .header .generated {
            font-size: 12px;
            color: #999;
          }
          .stats {
            display: flex;
            gap: 15px;
            margin-bottom: 30px;
          }
          .stat-card {
            flex: 1;
            padding: 15px;
            border-radius: 8px;
            text-align: center;
          }
          .stat-card.total {
            background: #E3F2FD;
            border: 2px solid #2196F3;
          }
          .stat-card.casual {
            background: #E8F5E9;
            border: 2px solid #4CAF50;
          }
          .stat-card.sick {
            background: #E1F5FE;
            border: 2px solid #2196F3;
          }
          .stat-card.unpaid {
            background: #FFEBEE;
            border: 2px solid #F44336;
          }
          .stat-label {
            font-size: 12px;
            color: #666;
            margin-bottom: 4px;
          }
          .stat-value {
            font-size: 24px;
            font-weight: bold;
          }
          table {
            width: 100%;
            border-collapse: collapse;
            background: white;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            border-radius: 8px;
            overflow: hidden;
          }
          thead {
            background: #007AFF;
            color: white;
          }
          th {
            padding: 14px 12px;
            text-align: left;
            font-weight: 600;
            font-size: 13px;
          }
          th.center {
            text-align: center;
          }
          tfoot {
            background: #F5F5F5;
            font-weight: 700;
          }
          tfoot td {
            padding: 14px 12px;
            border-top: 2px solid #007AFF;
          }
          .footer {
            margin-top: 30px;
            padding: 15px;
            background: #F5F5F5;
            border-radius: 8px;
            font-size: 11px;
            color: #666;
            text-align: center;
          }
        </style>
      </head>
      <body>
        <div class="header">
          <h1>MONTHLY LEAVE REPORT</h1>
          <div class="period">${months[selectedMonth - 1]} ${selectedYear}</div>
          <div class="generated">Generated on: ${new Date().toLocaleDateString(
            'en-IN',
            {
              day: '2-digit',
              month: 'short',
              year: 'numeric',
              hour: '2-digit',
              minute: '2-digit',
            },
          )}</div>
        </div>

        <div class="stats">
          <div class="stat-card total">
            <div class="stat-label">Total Employees</div>
            <div class="stat-value" style="color: #2196F3;">${
              reportData.length
            }</div>
          </div>
          <div class="stat-card casual">
            <div class="stat-label">Casual Leaves</div>
            <div class="stat-value" style="color: #4CAF50;">${totalCasual}</div>
          </div>
          <div class="stat-card sick">
            <div class="stat-label">Sick Leaves</div>
            <div class="stat-value" style="color: #2196F3;">${totalSick}</div>
          </div>
          <div class="stat-card unpaid">
            <div class="stat-label">Unpaid Leaves</div>
            <div class="stat-value" style="color: #F44336;">${totalUnpaid}</div>
          </div>
        </div>

        <table>
          <thead>
            <tr>
              <th class="center" style="width: 50px;">#</th>
              <th>Employee Name</th>
              <th>Department</th>
              <th class="center">Casual</th>
              <th class="center">Sick</th>
              <th class="center">Unpaid</th>
              <th class="center">Total Paid</th>
            </tr>
          </thead>
          <tbody>
            ${tableRows}
          </tbody>
          <tfoot>
            <tr>
              <td colspan="3" style="text-align: right; padding-right: 20px;">TOTAL</td>
              <td style="text-align: center; color: #4CAF50;">${totalCasual}</td>
              <td style="text-align: center; color: #2196F3;">${totalSick}</td>
              <td style="text-align: center; color: #F44336;">${totalUnpaid}</td>
              <td style="text-align: center; background: #E8F5E9;">${totalPaid}</td>
            </tr>
          </tfoot>
        </table>

        <div class="footer">
          This is a computer-generated report. For any queries, please contact HR department.
        </div>
      </body>
      </html>
    `;
  };

  const calculateTotals = () => {
    return {
      employees: filteredData.length,
      casual: filteredData.reduce((sum, emp) => sum + emp.casualLeaves, 0),
      sick: filteredData.reduce((sum, emp) => sum + emp.sickLeaves, 0),
      unpaid: filteredData.reduce((sum, emp) => sum + emp.unpaidLeaves, 0),
      totalPaid: filteredData.reduce(
        (sum, emp) => sum + emp.totalPaidLeaves,
        0,
      ),
    };
  };

  const totals = calculateTotals();

  if (loading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#007AFF" />
      </View>
    );
  }

  return (
    <View style={styles.container}>
      {/* <View style={styles.header}>
        <View></View>
        <View></View>
        <Text style={styles.headerTitle}>Monthly Report</Text>
        <View style={styles.headerActions}>
          <View></View>
          <View></View>
          <TouchableOpacity
            style={styles.headerActionButton}
            onPress={handleDownload}
          >
            <MaterialIcons name="download" size={22} color="#007AFF" />
          </TouchableOpacity>
        </View>
      </View> */}
      <View style={styles.periodSelector}>
        <TouchableOpacity
          style={styles.periodButton}
          onPress={() => setShowMonthPicker(!showMonthPicker)}
        >
          <MaterialIcons name="calendar-today" size={20} color="#007AFF" />
          <Text style={styles.periodText}>
            {months[selectedMonth - 1]} {selectedYear}
          </Text>
          <MaterialIcons
            name={showMonthPicker ? 'keyboard-arrow-up' : 'keyboard-arrow-down'}
            size={20}
            color="#007AFF"
          />
        </TouchableOpacity>
      </View>

      {showMonthPicker && (
        <View style={styles.pickerContainer}>
          <ScrollView
            horizontal
            showsHorizontalScrollIndicator={false}
            style={styles.monthScroll}
          >
            {months.map((month, index) => (
              <TouchableOpacity
                key={month}
                style={[
                  styles.monthChip,
                  selectedMonth === index + 1 && styles.monthChipActive,
                ]}
                onPress={() => {
                  setSelectedMonth(index + 1);
                  setShowMonthPicker(false);
                }}
              >
                <Text
                  style={[
                    styles.monthChipText,
                    selectedMonth === index + 1 && styles.monthChipTextActive,
                  ]}
                >
                  {month}
                </Text>
              </TouchableOpacity>
            ))}
          </ScrollView>

          <ScrollView
            horizontal
            showsHorizontalScrollIndicator={false}
            style={styles.yearScroll}
          >
            {years.map(year => (
              <TouchableOpacity
                key={year}
                style={[
                  styles.yearChip,
                  selectedYear === year && styles.yearChipActive,
                ]}
                onPress={() => {
                  setSelectedYear(year);
                  setShowMonthPicker(false);
                }}
              >
                <Text
                  style={[
                    styles.yearChipText,
                    selectedYear === year && styles.yearChipTextActive,
                  ]}
                >
                  {year}
                </Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>
      )}

      {/* Search Bar */}
      <View style={styles.searchContainer}>
        <MaterialIcons name="search" size={20} color="#999" />
        <TextInput
          style={styles.searchInput}
          placeholder="Search by name or department..."
          value={searchQuery}
          onChangeText={setSearchQuery}
          placeholderTextColor="#999"
        />
        {searchQuery ? (
          <TouchableOpacity onPress={() => setSearchQuery('')}>
            <MaterialIcons name="close" size={20} color="#999" />
          </TouchableOpacity>
        ) : null}
      </View>

      {/* Sort Options */}
      <View style={styles.sortContainer}>
        <Text style={styles.sortLabel}>Sort by:</Text>
        <View style={styles.sortButtons}>
          <TouchableOpacity
            style={[
              styles.sortButton,
              sortBy === 'name' && styles.sortButtonActive,
            ]}
            onPress={() => setSortBy('name')}
          >
            <Text
              style={[
                styles.sortButtonText,
                sortBy === 'name' && styles.sortButtonTextActive,
              ]}
            >
              Name
            </Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={[
              styles.sortButton,
              sortBy === 'department' && styles.sortButtonActive,
            ]}
            onPress={() => setSortBy('department')}
          >
            <Text
              style={[
                styles.sortButtonText,
                sortBy === 'department' && styles.sortButtonTextActive,
              ]}
            >
              Department
            </Text>
          </TouchableOpacity>
          <TouchableOpacity
            style={[
              styles.sortButton,
              sortBy === 'leaves' && styles.sortButtonActive,
            ]}
            onPress={() => setSortBy('leaves')}
          >
            <Text
              style={[
                styles.sortButtonText,
                sortBy === 'leaves' && styles.sortButtonTextActive,
              ]}
            >
              Leaves
            </Text>
          </TouchableOpacity>
        </View>
      </View>

      {/* Stats Cards */}
      <ScrollView
        horizontal
        showsHorizontalScrollIndicator={false}
        style={styles.statsContainer}
        contentContainerStyle={styles.statsContent}
      >
        <View style={[styles.statCard, styles.statCardTotal]}>
          <MaterialIcons name="people" size={24} color="#2196F3" />
          <Text style={styles.statValue}>{totals.employees}</Text>
          <Text style={styles.statLabel}>Employees</Text>
        </View>

        <View style={[styles.statCard, styles.statCardCasual]}>
          <MaterialIcons name="event-available" size={24} color="#4CAF50" />
          <Text style={styles.statValue}>{totals.casual}</Text>
          <Text style={styles.statLabel}>CL</Text>
        </View>

        <View style={[styles.statCard, styles.statCardSick]}>
          <MaterialIcons name="local-hospital" size={24} color="#2196F3" />
          <Text style={styles.statValue}>{totals.sick}</Text>
          <Text style={styles.statLabel}>Sick</Text>
        </View>

        <View style={[styles.statCard, styles.statCardUnpaid]}>
          <MaterialIcons name="event-busy" size={24} color="#F44336" />
          <Text style={styles.statValue}>{totals.unpaid}</Text>
          <Text style={styles.statLabel}>Unpaid</Text>
        </View>

        <View style={[styles.statCard, styles.statCardPaid]}>
          <MaterialIcons name="check-circle" size={24} color="#4CAF50" />
          <Text style={styles.statValue}>{totals.totalPaid}</Text>
          <Text style={styles.statLabel}>Total Paid</Text>
        </View>
      </ScrollView>

      {/* Employee List */}
      <ScrollView
        style={styles.listContainer}
        showsVerticalScrollIndicator={false}
      >
        {filteredData.length === 0 ? (
          <View style={styles.emptyContainer}>
            <MaterialIcons name="folder-open" size={64} color="#CCC" />
            <Text style={styles.emptyText}>No employees found</Text>
          </View>
        ) : (
          filteredData.map((employee, index) => (
            <View key={employee.employeeId} style={styles.employeeCard}>
              <View style={styles.employeeHeader}>
                <View style={styles.employeeInfo}>
                  <Text style={styles.employeeName}>{employee.name}</Text>
                  <Text style={styles.employeeDepartment}>
                    {employee.department}
                  </Text>
                </View>
                <Text style={styles.employeeTotal}>
                  {employee.totalPaidLeaves > 0
                    ? `${employee.totalPaidLeaves} days`
                    : 'No paid leave'}
                </Text>
              </View>

              <View style={styles.leaveStats}>
                <View style={styles.leaveStat}>
                  <View style={[styles.leaveIcon, styles.casualIcon]}>
                    <MaterialIcons
                      name="event-available"
                      size={16}
                      color="#4CAF50"
                    />
                  </View>
                  <View>
                    <Text style={styles.leaveStatLabel}>CL</Text>
                    <Text style={styles.leaveStatValue}>
                      {employee.casualLeaves}
                    </Text>
                  </View>
                </View>

                <View style={styles.leaveStat}>
                  <View style={[styles.leaveIcon, styles.sickIcon]}>
                    <MaterialIcons
                      name="local-hospital"
                      size={16}
                      color="#2196F3"
                    />
                  </View>
                  <View>
                    <Text style={styles.leaveStatLabel}>Sick</Text>
                    <Text style={styles.leaveStatValue}>
                      {employee.sickLeaves}
                    </Text>
                  </View>
                </View>

                <View style={styles.leaveStat}>
                  <View style={[styles.leaveIcon, styles.unpaidIcon]}>
                    <MaterialIcons
                      name="event-busy"
                      size={16}
                      color="#F44336"
                    />
                  </View>
                  <View>
                    <Text style={styles.leaveStatLabel}>Unpaid</Text>
                    <Text style={styles.leaveStatValue}>
                      {employee.unpaidLeaves}
                    </Text>
                  </View>
                </View>
              </View>
            </View>
          ))
        )}

        <View style={styles.bottomSpace} />
      </ScrollView>
    </View>
  );
};

export default MonthlyReportScreen;

// ... [Keep all your existing imports and logic]

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F8F9FA', // Slightly lighter gray for background
  },
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 16,
    backgroundColor: '#fff',
    borderBottomWidth: 1,
    borderBottomColor: '#EEEEEE',
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.1,
    shadowRadius: 2,
  },
  headerTitle: {
    fontSize: 18,
    fontWeight: '700',
    color: '#1A1A1A',
  },
  headerActions: {
    flexDirection: 'row',
    gap: 16,
  },
  headerActionButton: {
    padding: 4,
  },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#fff',
  },
  periodSelector: {
    backgroundColor: '#fff',
    padding: 12,
    marginTop: 2,
  },
  periodButton: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: '#F0F7FF',
    paddingVertical: 10,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: '#D0E7FF',
    gap: 8,
  },
  periodText: {
    fontSize: 16,
    fontWeight: '600',
    color: '#007AFF',
  },
  pickerContainer: {
    backgroundColor: '#fff',
    paddingVertical: 12,
    paddingHorizontal: 8,
    borderBottomWidth: 1,
    borderBottomColor: '#EEE',
  },
  monthScroll: {
    marginBottom: 10,
  },
  monthChip: {
    paddingHorizontal: 16,
    paddingVertical: 8,
    marginHorizontal: 4,
    borderRadius: 20,
    backgroundColor: '#F5F5F5',
  },
  monthChipActive: {
    backgroundColor: '#007AFF',
  },
  monthChipText: {
    fontSize: 14,
    color: '#666',
  },
  monthChipTextActive: {
    color: '#fff',
    fontWeight: '600',
  },
  yearScroll: {
    paddingBottom: 4,
  },
  yearChip: {
    paddingHorizontal: 20,
    paddingVertical: 6,
    marginHorizontal: 4,
    borderRadius: 10,
    backgroundColor: '#F5F5F5',
  },
  yearChipActive: {
    backgroundColor: '#333',
  },
  yearChipText: {
    fontSize: 14,
    color: '#666',
  },
  yearChipTextActive: {
    color: '#fff',
    fontWeight: '600',
  },
  searchContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#fff',
    margin: 16,
    paddingHorizontal: 12,
    borderRadius: 12,
    height: 45,
    borderWidth: 1,
    borderColor: '#E0E0E0',
  },
  searchInput: {
    flex: 1,
    fontSize: 15,
    color: '#333',
    paddingLeft: 8,
  },
  sortContainer: {
    flexDirection: 'row',
    alignItems: 'center',
    paddingHorizontal: 16,
    marginBottom: 8,
  },
  sortLabel: {
    fontSize: 13,
    color: '#888',
    marginRight: 10,
  },
  sortButtons: {
    flexDirection: 'row',
    gap: 8,
  },
  sortButton: {
    paddingHorizontal: 12,
    paddingVertical: 4,
    borderRadius: 8,
    backgroundColor: '#EEE',
  },
  sortButtonActive: {
    backgroundColor: '#007AFF',
  },
  sortButtonText: {
    fontSize: 12,
    color: '#666',
  },
  sortButtonTextActive: {
    color: '#fff',
    fontWeight: '500',
  },
  statsContainer: {
    maxHeight: 120,
    marginBottom: 8,
  },
  statsContent: {
    paddingHorizontal: 16,
    paddingBottom: 10,
  },
  statCard: {
    width: 100,
    height: 100,
    borderRadius: 16,
    padding: 12,
    marginRight: 12,
    justifyContent: 'center',
    alignItems: 'center',
    elevation: 3,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
  },
  statCardTotal: {
    backgroundColor: '#FFFFFF',
    borderLeftWidth: 4,
    borderLeftColor: '#999',
  },
  statCardCasual: {
    backgroundColor: '#E8F5E9',
    borderLeftWidth: 4,
    borderLeftColor: '#4CAF50',
  },
  statCardSick: {
    backgroundColor: '#E3F2FD',
    borderLeftWidth: 4,
    borderLeftColor: '#2196F3',
  },
  statCardUnpaid: {
    backgroundColor: '#FFEBEE',
    borderLeftWidth: 4,
    borderLeftColor: '#F44336',
  },
  statCardPaid: {
    backgroundColor: '#F3E5F5',
    borderLeftWidth: 4,
    borderLeftColor: '#9C27B0',
  },
  statValue: {
    fontSize: 20,
    fontWeight: '800',
    color: '#333',
    marginTop: 4,
  },
  statLabel: {
    fontSize: 11,
    color: '#666',
    fontWeight: '500',
  },
  listContainer: {
    flex: 1,
    paddingHorizontal: 16,
  },
  employeeCard: {
    backgroundColor: '#fff',
    borderRadius: 15,
    padding: 16,
    marginBottom: 12,
    borderWidth: 1,
    borderColor: '#F0F0F0',
    elevation: 2,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.05,
    shadowRadius: 2,
  },
  employeeHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    marginBottom: 12,
    paddingBottom: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#F5F5F5',
  },
  employeeInfo: {
    flex: 1,
  },
  employeeName: {
    fontSize: 16,
    fontWeight: '700',
    color: '#333',
    marginBottom: 2,
  },
  employeeDepartment: {
    fontSize: 13,
    color: '#888',
    textTransform: 'uppercase',
    letterSpacing: 0.5,
  },
  employeeTotal: {
    fontSize: 14,
    fontWeight: '800',
    color: '#4CAF50',
    backgroundColor: '#E8F5E9',
    paddingHorizontal: 10,
    paddingVertical: 4,
    borderRadius: 8,
    overflow: 'hidden',
  },
  leaveStats: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  leaveStat: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  leaveIcon: {
    width: 32,
    height: 32,
    borderRadius: 16,
    justifyContent: 'center',
    alignItems: 'center',
  },
  casualIcon: { backgroundColor: '#E8F5E9' },
  sickIcon: { backgroundColor: '#E3F2FD' },
  unpaidIcon: { backgroundColor: '#FFEBEE' },
  leaveStatLabel: {
    fontSize: 11,
    color: '#999',
    fontWeight: '600',
  },
  leaveStatValue: {
    fontSize: 15,
    fontWeight: '700',
    color: '#444',
  },
  emptyContainer: {
    alignItems: 'center',
    justifyContent: 'center',
    marginTop: 60,
  },
  emptyText: {
    marginTop: 12,
    fontSize: 16,
    color: '#BBB',
  },
  bottomSpace: {
    height: 40,
  },
});
