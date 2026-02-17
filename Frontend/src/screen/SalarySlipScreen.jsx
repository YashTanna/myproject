// import React, { useState, useEffect } from 'react';
// import {
//   StyleSheet,
//   View,
//   Text,
//   ScrollView,
//   TouchableOpacity,
//   ActivityIndicator,
//   Alert,
// } from 'react-native';
// import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
// import RNPrint from 'react-native-print';
// import { getSalarySlips } from '../api/api';

// const SalarySlipScreen = ({ navigation }) => {
//   const [salarySlips, setSalarySlips] = useState([]);
//   const [loading, setLoading] = useState(true);
//   const [selectedSlip, setSelectedSlip] = useState(null);

//   useEffect(() => {
//     // Update header after profile loads
//     navigation.setOptions({
//       headerRight: () => (
//         <TouchableOpacity
//           style={styles.headerActionButton}
//           onPress={handleDownload}
//         >
//           <MaterialIcons name="download" size={22} color="#007AFF" />
//         </TouchableOpacity>
//       ),
//       title: 'Profile',
//     });
//   }, [navigation]);

//   useEffect(() => {
//     fetchSalarySlips();
//     console.log('Full slip object : ', selectedSlip);
//   }, []);

//   const fetchSalarySlips = async () => {
//     try {
//       setLoading(true);
//       const data = await getSalarySlips();
//       const sortedSlips = data || [];
//       setSalarySlips(sortedSlips);
//       if (sortedSlips.length > 0) {
//         setSelectedSlip(sortedSlips[0]);
//       }
//     } catch (error) {
//       console.error('Error fetching salary slips:', error);
//       Alert.alert('Error', 'Failed to load salary slips');
//     } finally {
//       setLoading(false);
//     }
//   };

//   const formatCurrency = amount => {
//     return new Intl.NumberFormat('en-IN', {
//       style: 'currency',
//       currency: 'INR',
//       maximumFractionDigits: 0,
//     }).format(amount);
//   };

//   const formatMonth = (month, year) => {
//     const date = new Date(year, month - 1);
//     return date.toLocaleDateString('en-IN', {
//       month: 'long',
//       year: 'numeric',
//     });
//   };

//   const formatDate = dateString => {
//     const date = new Date(dateString);
//     return date.toLocaleDateString('en-IN', {
//       day: '2-digit',
//       month: 'short',
//       year: 'numeric',
//     });
//   };

//   const handleDownload = async () => {
//     try {
//       if (!selectedSlip) return;
//       const html = generatePDFHTML();
//       await RNPrint.print({
//         html,
//         jobName: `SalarySlip_${formatMonth(
//           selectedSlip.month,
//           selectedSlip.year,
//         ).replace(' ', '_')}`,
//       });
//     } catch (error) {
//       console.error('Print/Download error:', error);
//       Alert.alert('Error', 'Failed to download salary slip');
//     }
//   };

//   const generatePDFHTML = () => {
//     const leaveRequestsHTML = selectedSlip.leaveRequests
//       .map(
//         leave => `
//         <div style="background: #FFF9E6; padding: 12px; border-radius: 8px; margin-bottom: 8px; border-left: 3px solid #FF9800;">
//           <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
//             <span style="background: ${
//               leave.leaveType === 'UNPAID' ? '#FFEBEE' : '#E8F5E9'
//             };
//                          color: ${
//                            leave.leaveType === 'UNPAID' ? '#C62828' : '#2E7D32'
//                          };
//                          padding: 4px 8px; border-radius: 12px; font-size: 11px; font-weight: 600;">
//               ${leave.leaveType}
//             </span>
//             <span style="font-weight: 600;">${leave.approvedDays} ${
//           leave.approvedDays === 1 ? 'day' : 'days'
//         }</span>
//           </div>
//           <div style="display: flex; justify-content: space-between; font-size: 13px;">
//             <div>
//               <div style="color: #999; font-size: 11px;">From</div>
//               <div style="font-weight: 500;">${formatDate(leave.fromDate)}</div>
//             </div>
//             <div style="text-align: right;">
//               <div style="color: #999; font-size: 11px;">To</div>
//               <div style="font-weight: 500;">${formatDate(leave.toDate)}</div>
//             </div>
//           </div>
//         </div>
//       `,
//       )
//       .join('');

//     return `
//       <!DOCTYPE html>
//       <html>
//       <head>
//         <meta charset="utf-8">
//         <title>Salary Slip</title>
//         <style>
//           * { margin: 0; padding: 0; box-sizing: border-box; }
//           body {
//             font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif;
//             padding: 30px;
//             color: #333;
//             line-height: 1.6;
//           }
//           .header {
//             text-align: center;
//             padding-bottom: 20px;
//             border-bottom: 3px solid #007AFF;
//             margin-bottom: 30px;
//           }
//           .header h1 { font-size: 28px; color: #333; margin-bottom: 8px; }
//           .header .period { font-size: 18px; color: #007AFF; font-weight: 600; margin-bottom: 4px; }
//           .header .generated { font-size: 12px; color: #999; }
//           .net-salary {
//             background: #E8F5E9;
//             padding: 20px;
//             border-radius: 12px;
//             text-align: center;
//             margin-bottom: 30px;
//           }
//           .net-salary .label { font-size: 14px; color: #2E7D32; margin-bottom: 4px; }
//           .net-salary .amount { font-size: 36px; color: #1B5E20; font-weight: bold; }
//           .section { margin-bottom: 25px; }
//           .section-header {
//             display: flex;
//             align-items: center;
//             gap: 8px;
//             margin-bottom: 12px;
//             font-size: 18px;
//             font-weight: 600;
//           }
//           .detail-card {
//             background: #FAFAFA;
//             border-radius: 8px;
//             padding: 16px;
//           }
//           .detail-row {
//             display: flex;
//             justify-content: space-between;
//             padding: 10px 0;
//           }
//           .detail-label { color: #666; }
//           .detail-value { font-weight: 600; }
//           .earning-value { color: #2E7D32; }
//           .deduction-value { color: #F44336; }
//           .divider { height: 1px; background: #E0E0E0; margin: 8px 0; }
//           .total-row {
//             background: #F0F0F0;
//             margin: 0 -16px;
//             padding: 12px 16px;
//             border-radius: 8px;
//           }
//           .summary {
//             background: #F5F5F5;
//             border-radius: 8px;
//             padding: 20px;
//             margin-bottom: 20px;
//           }
//           .summary-row {
//             display: flex;
//             justify-content: space-between;
//             padding: 8px 0;
//           }
//           .summary-total { font-size: 18px; font-weight: 700; }
//           .summary-total .amount { color: #1B5E20; }
//           .footer {
//             display: flex;
//             align-items: center;
//             gap: 8px;
//             padding: 12px;
//             background: #F5F5F5;
//             border-radius: 8px;
//             font-size: 11px;
//             color: #666;
//           }
//           .info-box {
//             display: flex;
//             align-items: center;
//             gap: 8px;
//             padding: 8px 0;
//             color: #2E7D32;
//             font-style: italic;
//             font-size: 13px;
//           }
//           .no-deduction {
//             text-align: center;
//             padding: 12px;
//             color: #4CAF50;
//             font-weight: 500;
//           }
//         </style>
//       </head>
//       <body>
//         <div class="header">
//           <h1>SALARY SLIP</h1>
//           <div class="period">${formatMonth(
//             selectedSlip.month,
//             selectedSlip.year,
//           )}</div>
//           <div class="generated">Generated on: ${formatDate(
//             selectedSlip.generatedAt,
//           )}</div>
//         </div>

//         <div class="net-salary">
//           <div class="label">Net Salary</div>
//           <div class="amount">${formatCurrency(selectedSlip.netSalary)}</div>
//         </div>

//         <div class="section">
//           <div class="section-header">
//             <span style="color: #4CAF50;">●</span> Earnings
//           </div>
//           <div class="detail-card">
//             <div class="detail-row">
//               <span class="detail-label">Base Salary</span>
//               <span class="detail-value">${formatCurrency(
//                 selectedSlip.baseSalary,
//               )}</span>
//             </div>
//             ${
//               selectedSlip.paidLeaveEncashmentAmount > 0
//                 ? `
//             <div class="detail-row">
//               <span class="detail-label">Paid Leave Encashment</span>
//               <span class="detail-value earning-value">+${formatCurrency(
//                 selectedSlip.paidLeaveEncashmentAmount,
//               )}</span>
//             </div>
//             ${
//               selectedSlip.paidLeaveEncashmentDays > 0
//                 ? `
//             <div class="info-box">
//               <span>ℹ️</span>
//               <span>${selectedSlip.paidLeaveEncashmentDays} paid leave ${
//                     selectedSlip.paidLeaveEncashmentDays === 1 ? 'day' : 'days'
//                   } encashed</span>
//             </div>
//             `
//                 : ''
//             }
//             `
//                 : ''
//             }
//             <div class="divider"></div>
//             <div class="detail-row total-row">
//               <span class="detail-label" style="font-weight: 600;">Total Earnings</span>
//               <span class="detail-value earning-value" style="font-size: 16px;">${formatCurrency(
//                 selectedSlip.totalEarning,
//               )}</span>
//             </div>
//           </div>
//         </div>

//         <div class="section">
//           <div class="section-header">
//             <span style="color: #F44336;">●</span> Deductions
//           </div>
//           <div class="detail-card">
//             ${
//               selectedSlip.deduction > 0
//                 ? `
//               <div class="detail-row">
//                 <span class="detail-label">Unpaid Leave Deduction${
//                   selectedSlip.unpaidLeaveDays > 0
//                     ? ` (${selectedSlip.unpaidLeaveDays} ${
//                         selectedSlip.unpaidLeaveDays === 1 ? 'day' : 'days'
//                       })`
//                     : ''
//                 }</span>
//                 <span class="detail-value deduction-value">-${formatCurrency(
//                   selectedSlip.deduction,
//                 )}</span>
//               </div>
//             `
//                 : `
//               <div class="no-deduction">✓ No deductions this month</div>
//             `
//             }
//           </div>
//         </div>

//         ${
//           selectedSlip.leaveRequests && selectedSlip.leaveRequests.length > 0
//             ? `
//         <div class="section">
//           <div class="section-header">
//             <span style="color: #FF9800;">●</span> Leave Details
//           </div>
//           ${leaveRequestsHTML}
//         </div>
//         `
//             : ''
//         }

//         <div class="summary">
//           <div class="summary-row">
//             <span>Total Earnings</span>
//             <span class="detail-value earning-value">${formatCurrency(
//               selectedSlip.totalEarning,
//             )}</span>
//           </div>
//           ${
//             selectedSlip.deduction > 0
//               ? `
//           <div class="summary-row">
//             <span>Total Deductions</span>
//             <span class="detail-value deduction-value">-${formatCurrency(
//               selectedSlip.deduction,
//             )}</span>
//           </div>
//           `
//               : ''
//           }
//           <div class="divider"></div>
//           <div class="summary-row summary-total">
//             <span>Net Pay</span>
//             <span class="amount">${formatCurrency(
//               selectedSlip.netSalary,
//             )}</span>
//           </div>
//         </div>

//         <div class="footer">
//           <span>ℹ️</span>
//           <span>This is a computer-generated salary slip and does not require a signature.</span>
//         </div>
//       </body>
//       </html>
//     `;
//   };

//   if (loading) {
//     return (
//       <View style={styles.loadingContainer}>
//         <ActivityIndicator size="large" color="#007AFF" />
//       </View>
//     );
//   }

//   if (!selectedSlip) {
//     return (
//       <View style={styles.container}>
//         <View style={styles.header}>
//           <TouchableOpacity onPress={() => navigation.goBack()}>
//             <MaterialIcons name="arrow-back" size={24} color="#333" />
//           </TouchableOpacity>
//           <Text style={styles.headerTitle}>Salary Slip</Text>
//           <View style={{ width: 24 }} />
//         </View>
//         <View style={styles.emptyContainer}>
//           <MaterialIcons name="receipt-long" size={64} color="#CCC" />
//           <Text style={styles.emptyText}>No salary slips available</Text>
//         </View>
//       </View>
//     );
//   }

//   return (
//     <View style={styles.container}>
//       {/* <View style={styles.header}>
//         <View></View>
//         <Text style={styles.headerTitle}>Salary Slip</Text>
//         <View style={styles.headerActions}>
//           <TouchableOpacity
//             style={styles.headerActionButton}
//             onPress={handleDownload}
//           >
//             <MaterialIcons name="download" size={22} color="#007AFF" />
//           </TouchableOpacity>
//         </View>
//       </View> */}

//       <ScrollView
//         style={styles.scrollView}
//         showsVerticalScrollIndicator={false}
//       >
//         <View style={styles.monthSelector}>
//           <ScrollView
//             horizontal
//             showsHorizontalScrollIndicator={false}
//             contentContainerStyle={styles.monthScrollContent}
//           >
//             {salarySlips.map(slip => (
//               <TouchableOpacity
//                 key={slip.id}
//                 style={[
//                   styles.monthChip,
//                   selectedSlip.id === slip.id && styles.monthChipActive,
//                 ]}
//                 onPress={() => setSelectedSlip(slip)}
//               >
//                 <Text
//                   style={[
//                     styles.monthChipText,
//                     selectedSlip.id === slip.id && styles.monthChipTextActive,
//                   ]}
//                 >
//                   {formatMonth(slip.month, slip.year)}
//                 </Text>
//               </TouchableOpacity>
//             ))}
//           </ScrollView>
//         </View>

//         <View style={styles.slipContainer}>
//           <View style={styles.slipHeader}>
//             <Text style={styles.slipTitle}>SALARY SLIP</Text>
//             <Text style={styles.slipPeriod}>
//               {formatMonth(selectedSlip.month, selectedSlip.year)}
//             </Text>
//             <Text style={styles.generatedDate}>
//               Generated on: {formatDate(selectedSlip.generatedAt)}
//             </Text>
//           </View>

//           <View style={styles.netSalarySection}>
//             <Text style={styles.netSalaryLabel}>Net Salary</Text>
//             <Text style={styles.netSalaryAmount}>
//               {formatCurrency(selectedSlip.netSalary)}
//             </Text>
//           </View>

//           <View style={styles.section}>
//             <View style={styles.sectionHeader}>
//               <MaterialIcons name="add-circle" size={20} color="#4CAF50" />
//               <Text style={styles.sectionTitle}>Earnings</Text>
//             </View>
//             <View style={styles.detailCard}>
//               <View style={styles.detailRow}>
//                 <Text style={styles.detailLabel}>Base Salary</Text>
//                 <Text style={styles.detailValue}>
//                   {formatCurrency(selectedSlip.baseSalary)}
//                 </Text>
//               </View>

//               {selectedSlip.paidLeaveEncashmentAmount > 0 && (
//                 <>
//                   <View style={styles.detailRow}>
//                     <Text style={styles.detailLabel}>
//                       Paid Leave Encashment
//                     </Text>
//                     <Text style={[styles.detailValue, styles.earningValue]}>
//                       +{formatCurrency(selectedSlip.paidLeaveEncashmentAmount)}
//                     </Text>
//                   </View>
//                   {selectedSlip.paidLeaveEncashmentDays > 0 && (
//                     <View style={styles.infoBox}>
//                       <MaterialIcons name="info" size={16} color="#2E7D32" />
//                       <Text style={styles.infoBoxText}>
//                         {selectedSlip.paidLeaveEncashmentDays} paid leave{' '}
//                         {selectedSlip.paidLeaveEncashmentDays === 1
//                           ? 'day'
//                           : 'days'}{' '}
//                         encashed
//                       </Text>
//                     </View>
//                   )}
//                 </>
//               )}

//               <View style={styles.divider} />
//               <View style={[styles.detailRow, styles.totalRow]}>
//                 <Text style={[styles.detailLabel, styles.totalLabel]}>
//                   Total Earnings
//                 </Text>
//                 <Text
//                   style={[
//                     styles.detailValue,
//                     styles.earningValue,
//                     styles.totalValue,
//                   ]}
//                 >
//                   {formatCurrency(selectedSlip.totalEarning)}
//                 </Text>
//               </View>
//             </View>
//           </View>

//           <View style={styles.section}>
//             <View style={styles.sectionHeader}>
//               <MaterialIcons name="remove-circle" size={20} color="#F44336" />
//               <Text style={styles.sectionTitle}>Deductions</Text>
//             </View>
//             <View style={styles.detailCard}>
//               {selectedSlip.deduction > 0 ? (
//                 <View style={styles.detailRow}>
//                   <Text style={styles.detailLabel}>
//                     Unpaid Leave Deduction
//                     {selectedSlip.unpaidLeaveDays > 0 &&
//                       ` (${selectedSlip.unpaidLeaveDays} ${
//                         selectedSlip.unpaidLeaveDays === 1 ? 'day' : 'days'
//                       })`}
//                   </Text>
//                   <Text style={[styles.detailValue, styles.deductionValue]}>
//                     -{formatCurrency(selectedSlip.deduction)}
//                   </Text>
//                 </View>
//               ) : (
//                 <View style={styles.noDeductionBox}>
//                   <MaterialIcons
//                     name="check-circle"
//                     size={20}
//                     color="#4CAF50"
//                   />
//                   <Text style={styles.noDeductionText}>
//                     No deductions this month
//                   </Text>
//                 </View>
//               )}
//             </View>
//           </View>

//           {selectedSlip.leaveRequests &&
//             selectedSlip.leaveRequests.length > 0 && (
//               <View style={styles.section}>
//                 <View style={styles.sectionHeader}>
//                   <MaterialIcons name="event-busy" size={20} color="#FF9800" />
//                   <Text style={styles.sectionTitle}>Leave Details</Text>
//                 </View>
//                 {selectedSlip.leaveRequests.map((leave, index) => (
//                   <View
//                     key={leave.id}
//                     style={[
//                       styles.leaveCard,
//                       index > 0 && styles.leaveCardSpacing,
//                     ]}
//                   >
//                     <View style={styles.leaveHeader}>
//                       <View
//                         style={[
//                           styles.leaveTypeBadge,
//                           leave.leaveType === 'UNPAID'
//                             ? styles.unpaidLeaveBadge
//                             : styles.paidLeaveBadge,
//                         ]}
//                       >
//                         <Text
//                           style={[
//                             styles.leaveTypeText,
//                             leave.leaveType === 'UNPAID'
//                               ? styles.unpaidLeaveText
//                               : styles.paidLeaveText,
//                           ]}
//                         >
//                           {leave.leaveType}
//                         </Text>
//                       </View>
//                       <Text style={styles.leaveDays}>
//                         {leave.approvedDays}{' '}
//                         {leave.approvedDays === 1 ? 'day' : 'days'}
//                       </Text>
//                     </View>
//                     <View style={styles.leaveDates}>
//                       <View style={styles.dateItem}>
//                         <Text style={styles.dateLabel}>From</Text>
//                         <Text style={styles.dateValue}>
//                           {formatDate(leave.fromDate)}
//                         </Text>
//                       </View>
//                       <MaterialIcons
//                         name="arrow-forward"
//                         size={16}
//                         color="#999"
//                       />
//                       <View style={styles.dateItem}>
//                         <Text style={styles.dateLabel}>To</Text>
//                         <Text style={styles.dateValue}>
//                           {formatDate(leave.toDate)}
//                         </Text>
//                       </View>
//                     </View>
//                   </View>
//                 ))}
//               </View>
//             )}

//           <View style={styles.summarySection}>
//             <View style={styles.summaryRow}>
//               <Text style={styles.summaryLabel}>Total Earnings</Text>
//               <Text style={[styles.summaryValue, styles.earningValue]}>
//                 {formatCurrency(selectedSlip.totalEarning)}
//               </Text>
//             </View>
//             {selectedSlip.deduction > 0 && (
//               <View style={styles.summaryRow}>
//                 <Text style={styles.summaryLabel}>Total Deductions</Text>
//                 <Text style={[styles.summaryValue, styles.deductionValue]}>
//                   -{formatCurrency(selectedSlip.deduction)}
//                 </Text>
//               </View>
//             )}
//             <View style={styles.divider} />
//             <View style={styles.summaryRow}>
//               <Text style={styles.summaryTotalLabel}>Net Pay</Text>
//               <Text style={styles.summaryTotalValue}>
//                 {formatCurrency(selectedSlip.netSalary)}
//               </Text>
//             </View>
//           </View>

//           <View style={styles.footerNote}>
//             <MaterialIcons name="info-outline" size={16} color="#666" />
//             <Text style={styles.footerText}>
//               This is a computer-generated salary slip and does not require a
//               signature.
//             </Text>
//           </View>
//         </View>

//         <View style={styles.bottomSpace} />
//       </ScrollView>
//     </View>
//   );
// };

// export default SalarySlipScreen;

// const styles = StyleSheet.create({
//   container: { flex: 1, backgroundColor: '#F5F5F5' },
//   header: {
//     flexDirection: 'row',
//     justifyContent: 'space-between',
//     alignItems: 'center',
//     paddingHorizontal: 16,
//     paddingVertical: 16,
//     backgroundColor: '#fff',
//     borderBottomWidth: 1,
//     borderBottomColor: '#E0E0E0',
//   },
//   headerTitle: { fontSize: 20, fontWeight: '600', color: '#333' },
//   headerActions: { flexDirection: 'row', gap: 12 },
//   headerActionButton: { padding: 4 },
//   loadingContainer: {
//     flex: 1,
//     justifyContent: 'center',
//     alignItems: 'center',
//     backgroundColor: '#F5F5F5',
//   },
//   emptyContainer: { flex: 1, justifyContent: 'center', alignItems: 'center' },
//   emptyText: { fontSize: 16, color: '#999', marginTop: 16 },
//   scrollView: { flex: 1 },
//   monthSelector: {
//     backgroundColor: '#fff',
//     paddingVertical: 12,
//     borderBottomWidth: 1,
//     borderBottomColor: '#E0E0E0',
//   },
//   monthScrollContent: { paddingHorizontal: 16, gap: 8 },
//   monthChip: {
//     paddingHorizontal: 16,
//     paddingVertical: 8,
//     borderRadius: 20,
//     backgroundColor: '#F5F5F5',
//     borderWidth: 1,
//     borderColor: '#E0E0E0',
//   },
//   monthChipActive: { backgroundColor: '#007AFF', borderColor: '#007AFF' },
//   monthChipText: { fontSize: 14, fontWeight: '500', color: '#666' },
//   monthChipTextActive: { color: '#fff' },
//   slipContainer: {
//     margin: 16,
//     backgroundColor: '#fff',
//     borderRadius: 12,
//     padding: 20,
//     shadowColor: '#000',
//     shadowOffset: { width: 0, height: 2 },
//     shadowOpacity: 0.1,
//     shadowRadius: 4,
//     elevation: 3,
//   },
//   slipHeader: {
//     alignItems: 'center',
//     paddingBottom: 20,
//     borderBottomWidth: 2,
//     borderBottomColor: '#007AFF',
//     marginBottom: 20,
//   },
//   slipTitle: {
//     fontSize: 20,
//     fontWeight: 'bold',
//     color: '#333',
//     marginBottom: 8,
//   },
//   slipPeriod: {
//     fontSize: 16,
//     fontWeight: '600',
//     color: '#007AFF',
//     marginBottom: 4,
//   },
//   generatedDate: { fontSize: 12, color: '#999' },
//   netSalarySection: {
//     backgroundColor: '#E8F5E9',
//     borderRadius: 12,
//     padding: 16,
//     alignItems: 'center',
//     marginBottom: 20,
//   },
//   netSalaryLabel: { fontSize: 14, color: '#2E7D32', marginBottom: 4 },
//   netSalaryAmount: { fontSize: 32, fontWeight: 'bold', color: '#1B5E20' },
//   section: { marginBottom: 20 },
//   sectionHeader: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     gap: 8,
//     marginBottom: 12,
//   },
//   sectionTitle: { fontSize: 16, fontWeight: '600', color: '#333' },
//   detailCard: { backgroundColor: '#FAFAFA', borderRadius: 8, padding: 12 },
//   detailRow: {
//     flexDirection: 'row',
//     justifyContent: 'space-between',
//     alignItems: 'center',
//     paddingVertical: 8,
//   },
//   detailLabel: { fontSize: 14, color: '#666', flex: 1 },
//   detailValue: { fontSize: 14, fontWeight: '600', color: '#333' },
//   earningValue: { color: '#2E7D32' },
//   deductionValue: { color: '#F44336' },
//   totalRow: {
//     backgroundColor: '#F0F0F0',
//     marginHorizontal: -12,
//     paddingHorizontal: 12,
//     paddingVertical: 12,
//     borderRadius: 8,
//   },
//   totalLabel: { fontWeight: '600' },
//   totalValue: { fontSize: 16 },
//   divider: { height: 1, backgroundColor: '#E0E0E0', marginVertical: 4 },
//   leaveCard: {
//     backgroundColor: '#FFF9E6',
//     borderRadius: 8,
//     padding: 12,
//     borderLeftWidth: 3,
//     borderLeftColor: '#FF9800',
//   },
//   leaveCardSpacing: { marginTop: 8 },
//   leaveHeader: {
//     flexDirection: 'row',
//     justifyContent: 'space-between',
//     alignItems: 'center',
//     marginBottom: 8,
//   },
//   leaveTypeBadge: {
//     paddingHorizontal: 8,
//     paddingVertical: 4,
//     borderRadius: 12,
//   },
//   paidLeaveBadge: { backgroundColor: '#E8F5E9' },
//   unpaidLeaveBadge: { backgroundColor: '#FFEBEE' },
//   leaveTypeText: { fontSize: 11, fontWeight: '600' },
//   paidLeaveText: { color: '#2E7D32' },
//   unpaidLeaveText: { color: '#C62828' },
//   leaveDays: { fontSize: 14, fontWeight: '600', color: '#333' },
//   leaveDates: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     justifyContent: 'space-between',
//   },
//   dateItem: { flex: 1 },
//   dateLabel: { fontSize: 11, color: '#999', marginBottom: 2 },
//   dateValue: { fontSize: 13, fontWeight: '500', color: '#333' },
//   summarySection: {
//     backgroundColor: '#F5F5F5',
//     borderRadius: 8,
//     padding: 16,
//     marginBottom: 16,
//   },
//   summaryRow: {
//     flexDirection: 'row',
//     justifyContent: 'space-between',
//     paddingVertical: 8,
//   },
//   summaryLabel: { fontSize: 14, color: '#666' },
//   summaryValue: { fontSize: 14, fontWeight: '500', color: '#333' },
//   summaryTotalLabel: { fontSize: 16, fontWeight: '700', color: '#333' },
//   summaryTotalValue: { fontSize: 18, fontWeight: '700', color: '#1B5E20' },
//   footerNote: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     gap: 8,
//     padding: 12,
//     backgroundColor: '#F5F5F5',
//     borderRadius: 8,
//   },
//   footerText: { fontSize: 11, color: '#666', flex: 1 },
//   bottomSpace: { height: 32 },
//   infoBox: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     gap: 8,
//     paddingVertical: 8,
//   },
//   infoBoxText: { fontSize: 13, color: '#2E7D32', fontStyle: 'italic' },
//   noDeductionBox: {
//     flexDirection: 'row',
//     alignItems: 'center',
//     justifyContent: 'center',
//     gap: 8,
//     paddingVertical: 12,
//   },
//   noDeductionText: { fontSize: 14, color: '#4CAF50', fontWeight: '500' },
// });

import React, { useState, useEffect } from 'react';
import {
  StyleSheet,
  View,
  Text,
  ScrollView,
  TouchableOpacity,
  ActivityIndicator,
  Alert,
} from 'react-native';
import MaterialIcons from 'react-native-vector-icons/MaterialIcons';
import RNPrint from 'react-native-print';
import { getSalarySlips } from '../api/api';

const SalarySlipScreen = ({ navigation }) => {
  const [salarySlips, setSalarySlips] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedSlip, setSelectedSlip] = useState(null);

  useEffect(() => {
    navigation.setOptions({
      headerRight: () => (
        <TouchableOpacity
          style={styles.headerActionButton}
          onPress={handleDownload}
        >
          <MaterialIcons name="download" size={22} color="#007AFF" />
        </TouchableOpacity>
      ),
      title: 'Salary Slip',
    });
  }, [navigation, selectedSlip]);

  useEffect(() => {
    fetchSalarySlips();
  }, []);

  const fetchSalarySlips = async () => {
    try {
      setLoading(true);
      const data = await getSalarySlips();
      const sortedSlips = data || [];
      setSalarySlips(sortedSlips);
      if (sortedSlips.length > 0) {
        setSelectedSlip(sortedSlips[0]);
      }
    } catch (error) {
      console.error('Error fetching salary slips:', error);
      Alert.alert('Error', 'Failed to load salary slips');
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = amount => {
    return new Intl.NumberFormat('en-IN', {
      style: 'currency',
      currency: 'INR',
      maximumFractionDigits: 0,
    }).format(amount);
  };

  const formatMonth = (month, year) => {
    const date = new Date(year, month - 1);
    return date.toLocaleDateString('en-IN', {
      month: 'long',
      year: 'numeric',
    });
  };

  const formatDate = dateString => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    });
  };

  const getUnpaidLeaveDeduction = slip =>
    slip.deduction - (slip.pfEmployee || 0) - (slip.professionalTax || 0);

  const handleDownload = async () => {
    try {
      if (!selectedSlip) return;
      const html = generatePDFHTML();
      await RNPrint.print({
        html,
        jobName: `SalarySlip_${formatMonth(
          selectedSlip.month,
          selectedSlip.year,
        ).replace(' ', '_')}`,
      });
    } catch (error) {
      console.error('Print/Download error:', error);
      Alert.alert('Error', 'Failed to download salary slip');
    }
  };

  const generatePDFHTML = () => {
    const leaveRequestsHTML = selectedSlip.leaveRequests
      .map(
        leave => `
        <div style="background: #FFF9E6; padding: 12px; border-radius: 8px; margin-bottom: 8px; border-left: 3px solid #FF9800;">
          <div style="display: flex; justify-content: space-between; margin-bottom: 8px;">
            <span style="background: ${
              leave.leaveType === 'UNPAID' ? '#FFEBEE' : '#E8F5E9'
            };
                         color: ${
                           leave.leaveType === 'UNPAID' ? '#C62828' : '#2E7D32'
                         };
                         padding: 4px 8px; border-radius: 12px; font-size: 11px; font-weight: 600;">
              ${leave.leaveType}
            </span>
            <span style="font-weight: 600;">${leave.approvedDays} ${
          leave.approvedDays === 1 ? 'day' : 'days'
        }</span>
          </div>
          <div style="display: flex; justify-content: space-between; font-size: 13px;">
            <div>
              <div style="color: #999; font-size: 11px;">From</div>
              <div style="font-weight: 500;">${formatDate(leave.fromDate)}</div>
            </div>
            <div style="text-align: right;">
              <div style="color: #999; font-size: 11px;">To</div>
              <div style="font-weight: 500;">${formatDate(leave.toDate)}</div>
            </div>
          </div>
        </div>
      `,
      )
      .join('');

    return `
      <!DOCTYPE html>
      <html>
      <head>
        <meta charset="utf-8">
        <title>Salary Slip</title>
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; }
          body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Arial, sans-serif;
            padding: 30px;
            color: #333;
            line-height: 1.6;
          }
          .header {
            text-align: center;
            padding-bottom: 20px;
            border-bottom: 3px solid #007AFF;
            margin-bottom: 30px;
          }
          .header h1 { font-size: 28px; color: #333; margin-bottom: 8px; }
          .header .period { font-size: 18px; color: #007AFF; font-weight: 600; margin-bottom: 4px; }
          .header .generated { font-size: 12px; color: #999; }
          .net-salary {
            background: #E8F5E9;
            padding: 20px;
            border-radius: 12px;
            text-align: center;
            margin-bottom: 30px;
          }
          .net-salary .label { font-size: 14px; color: #2E7D32; margin-bottom: 4px; }
          .net-salary .amount { font-size: 36px; color: #1B5E20; font-weight: bold; }
          .section { margin-bottom: 25px; }
          .section-header {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 12px;
            font-size: 18px;
            font-weight: 600;
          }
          .detail-card {
            background: #FAFAFA;
            border-radius: 8px;
            padding: 16px;
          }
          .detail-row {
            display: flex;
            justify-content: space-between;
            padding: 10px 0;
          }
          .detail-label { color: #666; }
          .detail-value { font-weight: 600; }
          .earning-value { color: #2E7D32; }
          .deduction-value { color: #F44336; }
          .divider { height: 1px; background: #E0E0E0; margin: 8px 0; }
          .total-row {
            background: #F0F0F0;
            margin: 0 -16px;
            padding: 12px 16px;
            border-radius: 8px;
          }
          .summary {
            background: #F5F5F5;
            border-radius: 8px;
            padding: 20px;
            margin-bottom: 20px;
          }
          .summary-row {
            display: flex;
            justify-content: space-between;
            padding: 8px 0;
          }
          .summary-total { font-size: 18px; font-weight: 700; }
          .summary-total .amount { color: #1B5E20; }
          .footer {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 12px;
            background: #F5F5F5;
            border-radius: 8px;
            font-size: 11px;
            color: #666;
          }
          .info-box {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 8px 0;
            color: #2E7D32;
            font-style: italic;
            font-size: 13px;
          }
          .no-deduction {
            text-align: center;
            padding: 12px;
            color: #4CAF50;
            font-weight: 500;
          }
        </style>
      </head>
      <body>
        <div class="header">
          <h1>SALARY SLIP</h1>
          <div class="period">${formatMonth(
            selectedSlip.month,
            selectedSlip.year,
          )}</div>
          <div class="generated">Generated on: ${formatDate(
            selectedSlip.generatedAt,
          )}</div>
        </div>

        <div class="net-salary">
          <div class="label">Net Salary</div>
          <div class="amount">${formatCurrency(selectedSlip.netSalary)}</div>
        </div>

        <div class="section">
          <div class="section-header">
            <span style="color: #4CAF50;">●</span> Earnings
          </div>
          <div class="detail-card">
            <div class="detail-row">
              <span class="detail-label">Base Salary</span>
              <span class="detail-value">${formatCurrency(
                selectedSlip.baseSalary,
              )}</span>
            </div>
            ${
              selectedSlip.paidLeaveEncashmentAmount > 0
                ? `
            <div class="detail-row">
              <span class="detail-label">Paid Leave Encashment</span>
              <span class="detail-value earning-value">+${formatCurrency(
                selectedSlip.paidLeaveEncashmentAmount,
              )}</span>
            </div>
            ${
              selectedSlip.paidLeaveEncashmentDays > 0
                ? `
            <div class="info-box">
              <span>ℹ️</span>
              <span>${selectedSlip.paidLeaveEncashmentDays} paid leave ${
                    selectedSlip.paidLeaveEncashmentDays === 1 ? 'day' : 'days'
                  } encashed</span>
            </div>
            `
                : ''
            }
            `
                : ''
            }
            <div class="divider"></div>
            <div class="detail-row total-row">
              <span class="detail-label" style="font-weight: 600;">Total Earnings</span>
              <span class="detail-value earning-value" style="font-size: 16px;">${formatCurrency(
                selectedSlip.totalEarning,
              )}</span>
            </div>
          </div>
        </div>

        <div class="section">
          <div class="section-header">
            <span style="color: #F44336;">●</span> Deductions
          </div>
          <div class="detail-card">
            ${selectedSlip.pfEmployee > 0 ? `
              <div class="detail-row">
                <span class="detail-label">Employee PF (12%)</span>
                <span class="detail-value deduction-value">-${formatCurrency(selectedSlip.pfEmployee)}</span>
              </div>
            ` : ''}
            ${selectedSlip.professionalTax > 0 ? `
              <div class="detail-row">
                <span class="detail-label">Professional Tax</span>
                <span class="detail-value deduction-value">-${formatCurrency(selectedSlip.professionalTax)}</span>
              </div>
            ` : ''}
            ${selectedSlip.unpaidLeaveDays > 0 ? `
              <div class="detail-row">
                <span class="detail-label">Unpaid Leave Deduction (${selectedSlip.unpaidLeaveDays} ${selectedSlip.unpaidLeaveDays === 1 ? 'day' : 'days'})</span>
                <span class="detail-value deduction-value">-${formatCurrency(getUnpaidLeaveDeduction(selectedSlip))}</span>
              </div>
            ` : ''}
            ${selectedSlip.deduction > 0 ? `
              <div class="divider"></div>
              <div class="detail-row total-row">
                <span class="detail-label" style="font-weight: 600;">Total Deductions</span>
                <span class="detail-value deduction-value" style="font-size: 16px;">-${formatCurrency(selectedSlip.deduction)}</span>
              </div>
            ` : `
              <div class="no-deduction">✓ No deductions this month</div>
            `}
          </div>
          ${selectedSlip.pfEmployer > 0 ? `
            <div style="margin-top: 8px; padding: 10px; background: #E3F2FD; border-radius: 8px; border-left: 3px solid #1565C0; font-size: 12px; color: #1565C0;">
              ℹ️ Employer PF Contribution (12%): ${formatCurrency(selectedSlip.pfEmployer)}
            </div>
          ` : ''}
        </div>

        ${
          selectedSlip.leaveRequests && selectedSlip.leaveRequests.length > 0
            ? `
        <div class="section">
          <div class="section-header">
            <span style="color: #FF9800;">●</span> Leave Details
          </div>
          ${leaveRequestsHTML}
        </div>
        `
            : ''
        }

        <div class="summary">
          <div class="summary-row">
            <span>Total Earnings</span>
            <span class="detail-value earning-value">${formatCurrency(selectedSlip.totalEarning)}</span>
          </div>
          ${selectedSlip.pfEmployee > 0 ? `
          <div class="summary-row">
            <span>Employee PF (12%)</span>
            <span class="detail-value deduction-value">-${formatCurrency(selectedSlip.pfEmployee)}</span>
          </div>
          ` : ''}
          ${selectedSlip.professionalTax > 0 ? `
          <div class="summary-row">
            <span>Professional Tax</span>
            <span class="detail-value deduction-value">-${formatCurrency(selectedSlip.professionalTax)}</span>
          </div>
          ` : ''}
          ${selectedSlip.unpaidLeaveDays > 0 ? `
          <div class="summary-row">
            <span>Unpaid Leave Deduction</span>
            <span class="detail-value deduction-value">-${formatCurrency(getUnpaidLeaveDeduction(selectedSlip))}</span>
          </div>
          ` : ''}
          <div class="divider"></div>
          <div class="summary-row summary-total">
            <span>Net Pay</span>
            <span class="amount">${formatCurrency(selectedSlip.netSalary)}</span>
          </div>
        </div>

        <div class="footer">
          <span>ℹ️</span>
          <span>This is a computer-generated salary slip and does not require a signature.</span>
        </div>
      </body>
      </html>
    `;
  };

  if (loading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#007AFF" />
      </View>
    );
  }

  if (!selectedSlip) {
    return (
      <View style={styles.emptyContainer}>
        <MaterialIcons name="receipt-long" size={64} color="#CCC" />
        <Text style={styles.emptyText}>No salary slips available</Text>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <ScrollView
        style={styles.scrollView}
        showsVerticalScrollIndicator={false}
      >
        <View style={styles.monthSelector}>
          <ScrollView
            horizontal
            showsHorizontalScrollIndicator={false}
            contentContainerStyle={styles.monthScrollContent}
          >
            {salarySlips.map(slip => (
              <TouchableOpacity
                key={slip.id}
                style={[
                  styles.monthChip,
                  selectedSlip.id === slip.id && styles.monthChipActive,
                ]}
                onPress={() => setSelectedSlip(slip)}
              >
                <Text
                  style={[
                    styles.monthChipText,
                    selectedSlip.id === slip.id && styles.monthChipTextActive,
                  ]}
                >
                  {formatMonth(slip.month, slip.year)}
                </Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>

        <View style={styles.slipContainer}>
          <View style={styles.slipHeader}>
            <Text style={styles.slipTitle}>SALARY SLIP</Text>
            <Text style={styles.slipPeriod}>
              {formatMonth(selectedSlip.month, selectedSlip.year)}
            </Text>
            <Text style={styles.generatedDate}>
              Generated on: {formatDate(selectedSlip.generatedAt)}
            </Text>
          </View>

          <View style={styles.netSalarySection}>
            <Text style={styles.netSalaryLabel}>Net Salary</Text>
            <Text style={styles.netSalaryAmount}>
              {formatCurrency(selectedSlip.netSalary)}
            </Text>
          </View>

          <View style={styles.section}>
            <View style={styles.sectionHeader}>
              <MaterialIcons name="add-circle" size={20} color="#4CAF50" />
              <Text style={styles.sectionTitle}>Earnings</Text>
            </View>
            <View style={styles.detailCard}>
              <View style={styles.detailRow}>
                <Text style={styles.detailLabel}>Base Salary</Text>
                <Text style={styles.detailValue}>
                  {formatCurrency(selectedSlip.baseSalary)}
                </Text>
              </View>

              {selectedSlip.paidLeaveEncashmentAmount > 0 && (
                <>
                  <View style={styles.detailRow}>
                    <Text style={styles.detailLabel}>
                      Paid Leave Encashment
                    </Text>
                    <Text style={[styles.detailValue, styles.earningValue]}>
                      +{formatCurrency(selectedSlip.paidLeaveEncashmentAmount)}
                    </Text>
                  </View>
                  {selectedSlip.paidLeaveEncashmentDays > 0 && (
                    <View style={styles.infoBox}>
                      <MaterialIcons name="info" size={16} color="#2E7D32" />
                      <Text style={styles.infoBoxText}>
                        {selectedSlip.paidLeaveEncashmentDays} paid leave{' '}
                        {selectedSlip.paidLeaveEncashmentDays === 1
                          ? 'day'
                          : 'days'}{' '}
                        encashed
                      </Text>
                    </View>
                  )}
                </>
              )}

              <View style={styles.divider} />
              <View style={[styles.detailRow, styles.totalRow]}>
                <Text style={[styles.detailLabel, styles.totalLabel]}>
                  Total Earnings
                </Text>
                <Text
                  style={[
                    styles.detailValue,
                    styles.earningValue,
                    styles.totalValue,
                  ]}
                >
                  {formatCurrency(selectedSlip.totalEarning)}
                </Text>
              </View>
            </View>
          </View>

          <View style={styles.section}>
            <View style={styles.sectionHeader}>
              <MaterialIcons name="remove-circle" size={20} color="#F44336" />
              <Text style={styles.sectionTitle}>Deductions</Text>
            </View>
            <View style={styles.detailCard}>
              {selectedSlip.pfEmployee > 0 && (
                <View style={styles.detailRow}>
                  <Text style={styles.detailLabel}>Employee PF (12%)</Text>
                  <Text style={[styles.detailValue, styles.deductionValue]}>
                    -{formatCurrency(selectedSlip.pfEmployee)}
                  </Text>
                </View>
              )}

              {selectedSlip.professionalTax > 0 && (
                <View style={styles.detailRow}>
                  <Text style={styles.detailLabel}>Professional Tax</Text>
                  <Text style={[styles.detailValue, styles.deductionValue]}>
                    -{formatCurrency(selectedSlip.professionalTax)}
                  </Text>
                </View>
              )}

              {selectedSlip.unpaidLeaveDays > 0 && (
                <View style={styles.detailRow}>
                  <Text style={styles.detailLabel}>
                    Unpaid Leave Deduction ({selectedSlip.unpaidLeaveDays}{' '}
                    {selectedSlip.unpaidLeaveDays === 1 ? 'day' : 'days'})
                  </Text>
                  <Text style={[styles.detailValue, styles.deductionValue]}>
                    -{formatCurrency(getUnpaidLeaveDeduction(selectedSlip))}
                  </Text>
                </View>
              )}

              {selectedSlip.deduction > 0 ? (
                <>
                  <View style={styles.divider} />
                  <View style={[styles.detailRow, styles.totalRow]}>
                    <Text style={[styles.detailLabel, styles.totalLabel]}>
                      Total Deductions
                    </Text>
                    <Text
                      style={[
                        styles.detailValue,
                        styles.deductionValue,
                        styles.totalValue,
                      ]}>
                      -{formatCurrency(selectedSlip.deduction)}
                    </Text>
                  </View>
                </>
              ) : (
                <View style={styles.noDeductionBox}>
                  <MaterialIcons
                    name="check-circle"
                    size={20}
                    color="#4CAF50"
                  />
                  <Text style={styles.noDeductionText}>
                    No deductions this month
                  </Text>
                </View>
              )}
            </View>

            {selectedSlip.pfEmployer > 0 && (
              <View style={styles.employerPfCard}>
                <MaterialIcons name="info-outline" size={16} color="#1565C0" />
                <Text style={styles.employerPfText}>
                  Employer PF Contribution (12%):{' '}
                  {formatCurrency(selectedSlip.pfEmployer)}
                </Text>
              </View>
            )}
          </View>

          {selectedSlip.leaveRequests &&
            selectedSlip.leaveRequests.length > 0 && (
              <View style={styles.section}>
                <View style={styles.sectionHeader}>
                  <MaterialIcons name="event-busy" size={20} color="#FF9800" />
                  <Text style={styles.sectionTitle}>Leave Details</Text>
                </View>
                {selectedSlip.leaveRequests.map((leave, index) => (
                  <View
                    key={leave.id}
                    style={[
                      styles.leaveCard,
                      index > 0 && styles.leaveCardSpacing,
                    ]}
                  >
                    <View style={styles.leaveHeader}>
                      <View
                        style={[
                          styles.leaveTypeBadge,
                          leave.leaveType === 'UNPAID'
                            ? styles.unpaidLeaveBadge
                            : styles.paidLeaveBadge,
                        ]}
                      >
                        <Text
                          style={[
                            styles.leaveTypeText,
                            leave.leaveType === 'UNPAID'
                              ? styles.unpaidLeaveText
                              : styles.paidLeaveText,
                          ]}
                        >
                          {leave.leaveType}
                        </Text>
                      </View>
                      <Text style={styles.leaveDays}>
                        {leave.approvedDays}{' '}
                        {leave.approvedDays === 1 ? 'day' : 'days'}
                      </Text>
                    </View>
                    <View style={styles.leaveDates}>
                      <View style={styles.dateItem}>
                        <Text style={styles.dateLabel}>From</Text>
                        <Text style={styles.dateValue}>
                          {formatDate(leave.fromDate)}
                        </Text>
                      </View>
                      <MaterialIcons
                        name="arrow-forward"
                        size={16}
                        color="#999"
                      />
                      <View style={styles.dateItem}>
                        <Text style={styles.dateLabel}>To</Text>
                        <Text style={styles.dateValue}>
                          {formatDate(leave.toDate)}
                        </Text>
                      </View>
                    </View>
                  </View>
                ))}
              </View>
            )}

          <View style={styles.summarySection}>
            <View style={styles.summaryRow}>
              <Text style={styles.summaryLabel}>Total Earnings</Text>
              <Text style={[styles.summaryValue, styles.earningValue]}>
                {formatCurrency(selectedSlip.totalEarning)}
              </Text>
            </View>
            {selectedSlip.pfEmployee > 0 && (
              <View style={styles.summaryRow}>
                <Text style={styles.summaryLabel}>Employee PF (12%)</Text>
                <Text style={[styles.summaryValue, styles.deductionValue]}>
                  -{formatCurrency(selectedSlip.pfEmployee)}
                </Text>
              </View>
            )}
            {selectedSlip.professionalTax > 0 && (
              <View style={styles.summaryRow}>
                <Text style={styles.summaryLabel}>Professional Tax</Text>
                <Text style={[styles.summaryValue, styles.deductionValue]}>
                  -{formatCurrency(selectedSlip.professionalTax)}
                </Text>
              </View>
            )}
            {selectedSlip.unpaidLeaveDays > 0 && (
              <View style={styles.summaryRow}>
                <Text style={styles.summaryLabel}>Unpaid Leave Deduction</Text>
                <Text style={[styles.summaryValue, styles.deductionValue]}>
                  -{formatCurrency(getUnpaidLeaveDeduction(selectedSlip))}
                </Text>
              </View>
            )}
            <View style={styles.divider} />
            <View style={styles.summaryRow}>
              <Text style={styles.summaryTotalLabel}>Net Pay</Text>
              <Text style={styles.summaryTotalValue}>
                {formatCurrency(selectedSlip.netSalary)}
              </Text>
            </View>
          </View>

          <View style={styles.footerNote}>
            <MaterialIcons name="info-outline" size={16} color="#666" />
            <Text style={styles.footerText}>
              This is a computer-generated salary slip and does not require a
              signature.
            </Text>
          </View>
        </View>

        <View style={styles.bottomSpace} />
      </ScrollView>
    </View>
  );
};

export default SalarySlipScreen;

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#F5F5F5' },
  headerActionButton: { paddingHorizontal: 16 },
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#F5F5F5',
  },
  emptyContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#F5F5F5',
  },
  emptyText: { fontSize: 16, color: '#999', marginTop: 16 },
  scrollView: { flex: 1 },
  monthSelector: {
    backgroundColor: '#fff',
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#E0E0E0',
  },
  monthScrollContent: { paddingHorizontal: 16, gap: 8 },
  monthChip: {
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 20,
    backgroundColor: '#F5F5F5',
    borderWidth: 1,
    borderColor: '#E0E0E0',
  },
  monthChipActive: { backgroundColor: '#007AFF', borderColor: '#007AFF' },
  monthChipText: { fontSize: 14, fontWeight: '500', color: '#666' },
  monthChipTextActive: { color: '#fff' },
  slipContainer: {
    margin: 16,
    backgroundColor: '#fff',
    borderRadius: 12,
    padding: 20,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 2 },
    shadowOpacity: 0.1,
    shadowRadius: 4,
    elevation: 3,
  },
  slipHeader: {
    alignItems: 'center',
    paddingBottom: 20,
    borderBottomWidth: 2,
    borderBottomColor: '#007AFF',
    marginBottom: 20,
  },
  slipTitle: {
    fontSize: 20,
    fontWeight: 'bold',
    color: '#333',
    marginBottom: 8,
  },
  slipPeriod: {
    fontSize: 16,
    fontWeight: '600',
    color: '#007AFF',
    marginBottom: 4,
  },
  generatedDate: { fontSize: 12, color: '#999' },
  netSalarySection: {
    backgroundColor: '#E8F5E9',
    borderRadius: 12,
    padding: 16,
    alignItems: 'center',
    marginBottom: 20,
  },
  netSalaryLabel: { fontSize: 14, color: '#2E7D32', marginBottom: 4 },
  netSalaryAmount: { fontSize: 32, fontWeight: 'bold', color: '#1B5E20' },
  section: { marginBottom: 20 },
  sectionHeader: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    marginBottom: 12,
  },
  sectionTitle: { fontSize: 16, fontWeight: '600', color: '#333' },
  detailCard: { backgroundColor: '#FAFAFA', borderRadius: 8, padding: 12 },
  detailRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 8,
  },
  detailLabel: { fontSize: 14, color: '#666', flex: 1 },
  detailValue: { fontSize: 14, fontWeight: '600', color: '#333' },
  earningValue: { color: '#2E7D32' },
  deductionValue: { color: '#F44336' },
  totalRow: {
    backgroundColor: '#F0F0F0',
    marginHorizontal: -12,
    paddingHorizontal: 12,
    paddingVertical: 12,
    borderRadius: 8,
  },
  totalLabel: { fontWeight: '600' },
  totalValue: { fontSize: 16 },
  divider: { height: 1, backgroundColor: '#E0E0E0', marginVertical: 4 },
  leaveCard: {
    backgroundColor: '#FFF9E6',
    borderRadius: 8,
    padding: 12,
    borderLeftWidth: 3,
    borderLeftColor: '#FF9800',
  },
  leaveCardSpacing: { marginTop: 8 },
  leaveHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 8,
  },
  leaveTypeBadge: {
    paddingHorizontal: 8,
    paddingVertical: 4,
    borderRadius: 12,
  },
  paidLeaveBadge: { backgroundColor: '#E8F5E9' },
  unpaidLeaveBadge: { backgroundColor: '#FFEBEE' },
  leaveTypeText: { fontSize: 11, fontWeight: '600' },
  paidLeaveText: { color: '#2E7D32' },
  unpaidLeaveText: { color: '#C62828' },
  leaveDays: { fontSize: 14, fontWeight: '600', color: '#333' },
  leaveDates: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  dateItem: { flex: 1 },
  dateLabel: { fontSize: 11, color: '#999', marginBottom: 2 },
  dateValue: { fontSize: 13, fontWeight: '500', color: '#333' },
  summarySection: {
    backgroundColor: '#F5F5F5',
    borderRadius: 8,
    padding: 16,
    marginBottom: 16,
  },
  summaryRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingVertical: 8,
  },
  summaryLabel: { fontSize: 14, color: '#666' },
  summaryValue: { fontSize: 14, fontWeight: '500', color: '#333' },
  summaryTotalLabel: { fontSize: 16, fontWeight: '700', color: '#333' },
  summaryTotalValue: { fontSize: 18, fontWeight: '700', color: '#1B5E20' },
  footerNote: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    padding: 12,
    backgroundColor: '#F5F5F5',
    borderRadius: 8,
  },
  footerText: { fontSize: 11, color: '#666', flex: 1 },
  bottomSpace: { height: 32 },
  infoBox: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    paddingVertical: 8,
  },
  infoBoxText: { fontSize: 13, color: '#2E7D32', fontStyle: 'italic' },
  noDeductionBox: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: 8,
    paddingVertical: 12,
  },
  noDeductionText: { fontSize: 14, color: '#4CAF50', fontWeight: '500' },
  employerPfCard: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
    marginTop: 8,
    padding: 10,
    backgroundColor: '#E3F2FD',
    borderRadius: 8,
    borderLeftWidth: 3,
    borderLeftColor: '#1565C0',
  },
  employerPfText: {
    fontSize: 12,
    color: '#1565C0',
    fontWeight: '500',
    flex: 1,
  },
});
