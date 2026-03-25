package com.example.shadow_shield.sos;

import android.Manifest;
import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.BatteryManager;
import android.os.Build;
import android.telephony.SmsManager;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import com.example.shadow_shield.utils.LocationHelper;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SOSManager {

    private static final String SMS_SENT_ACTION = "com.example.shadow_shield.SMS_SENT";
    private static final String SMS_DELIVERED_ACTION = "com.example.shadow_shield.SMS_DELIVERED";
    private static BroadcastReceiver smsSentReceiver;
    private static BroadcastReceiver smsDeliveredReceiver;

    // Register receivers to monitor SMS sending and delivery status
    private static void registerSMSReceivers(Context context) {
        
        // Unregister existing receivers if any
        unregisterSMSReceivers(context);

        // SMS Sent Receiver
        smsSentReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int resultCode = getResultCode();
                String message;
                
                switch (resultCode) {
                    case Activity.RESULT_OK:
                        message = "✓ SMS sent successfully";
                        Log.d("ShadowShield", message);
                        break;
                    case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                        message = "✗ SMS failed: Generic failure";
                        Log.e("ShadowShield", message);
                        break;
                    case SmsManager.RESULT_ERROR_NO_SERVICE:
                        message = "✗ SMS failed: No service";
                        Log.e("ShadowShield", message);
                        break;
                    case SmsManager.RESULT_ERROR_NULL_PDU:
                        message = "✗ SMS failed: Null PDU";
                        Log.e("ShadowShield", message);
                        break;
                    case SmsManager.RESULT_ERROR_RADIO_OFF:
                        message = "✗ SMS failed: Radio off";
                        Log.e("ShadowShield", message);
                        break;
                    default:
                        message = "✗ SMS failed: Unknown error (" + resultCode + ")";
                        Log.e("ShadowShield", message);
                        break;
                }
                
                // Silent logging only - removed Toasts as requested for stealth
            }
        };

        // SMS Delivered Receiver
        smsDeliveredReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int resultCode = getResultCode();
                
                switch (resultCode) {
                    case Activity.RESULT_OK:
                        Log.d("ShadowShield", "✓ SMS delivered");
                        break;
                    case Activity.RESULT_CANCELED:
                        Log.e("ShadowShield", "✗ SMS not delivered");
                        break;
                    default:
                        Log.e("ShadowShield", "✗ SMS delivery status unknown");
                        break;
                }
            }
        };

        IntentFilter sentFilter = new IntentFilter(SMS_SENT_ACTION);
        IntentFilter deliveredFilter = new IntentFilter(SMS_DELIVERED_ACTION);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(smsSentReceiver, sentFilter, Context.RECEIVER_EXPORTED);
            context.registerReceiver(smsDeliveredReceiver, deliveredFilter, Context.RECEIVER_EXPORTED);
        } else {
            context.registerReceiver(smsSentReceiver, sentFilter);
            context.registerReceiver(smsDeliveredReceiver, deliveredFilter);
        }
        
        Log.d("ShadowShield", "SMS receivers registered");
    }

    // Unregister SMS receivers
    private static void unregisterSMSReceivers(Context context) {
        try {
            if (smsSentReceiver != null) {
                context.unregisterReceiver(smsSentReceiver);
                smsSentReceiver = null;
            }
            if (smsDeliveredReceiver != null) {
                context.unregisterReceiver(smsDeliveredReceiver);
                smsDeliveredReceiver = null;
            }
            Log.d("ShadowShield", "SMS receivers unregistered");
        } catch (IllegalArgumentException e) {
            // Receiver not registered, ignore
            Log.d("ShadowShield", "Receivers already unregistered");
        }
    }

    // Public method to cleanup receivers (call from Activity onDestroy)
    public static void cleanupReceivers(Context context) {
        unregisterSMSReceivers(context);
    }

    // Get current battery level and status
    private static String getBatteryInfo(Context context) {
        try {
            IntentFilter ifilter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent batteryStatus = context.registerReceiver(null, ifilter);
            
            if (batteryStatus == null) return "Unknown";
            
            int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            
            float batteryPct = (level / (float) scale) * 100;
            
            boolean isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                               status == BatteryManager.BATTERY_STATUS_FULL;
            
            return String.format(Locale.US, "%.0f%%%s", 
                    batteryPct, isCharging ? " (Charging)" : "");
        } catch (Exception e) {
            Log.e("ShadowShield", "Error getting battery info: " + e.getMessage());
            return "Unknown";
        }
    }

    // Get device information
    private static String getDeviceInfo() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL;
        String androidVersion = Build.VERSION.RELEASE;
        
        return manufacturer + " " + model + " (Android " + androidVersion + ")";
    }

    // Get network type (WiFi, Mobile Data, etc.)
    private static String getNetworkInfo(Context context) {
        try {
            TelephonyManager telephonyManager = 
                    (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            
            if (telephonyManager == null) return "Unknown";
            
            // Check for WiFi connectivity
            android.net.ConnectivityManager connectivityManager = 
                    (android.net.ConnectivityManager) context.getSystemService(
                            Context.CONNECTIVITY_SERVICE);
            
            if (connectivityManager != null) {
                android.net.NetworkInfo activeNetwork = connectivityManager.getActiveNetworkInfo();
                
                if (activeNetwork != null && activeNetwork.isConnected()) {
                    if (activeNetwork.getType() == android.net.ConnectivityManager.TYPE_WIFI) {
                        return "WiFi Connected";
                    } else if (activeNetwork.getType() == android.net.ConnectivityManager.TYPE_MOBILE) {
                        return "Mobile Data";
                    }
                }
            }
            
            return "No Connection";
        } catch (Exception e) {
            Log.e("ShadowShield", "Error getting network info: " + e.getMessage());
            return "Unknown";
        }
    }

    // Get current timestamp formatted string
    private static String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Get reverse geocoded address from coordinates
    private static String getAddressFromLocation(Context context, double latitude, double longitude) {
        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            
            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                StringBuilder fullAddress = new StringBuilder();
                
                // Build complete address
                if (address.getAddressLine(0) != null) {
                    fullAddress.append(address.getAddressLine(0));
                }
                
                // Add city, state, country if available
                String city = address.getLocality();
                String state = address.getAdminArea();
                String country = address.getCountryName();
                
                if (city != null || state != null || country != null) {
                    if (fullAddress.length() > 0) {
                        fullAddress.append("\n");
                    }
                    
                    if (city != null) fullAddress.append(city);
                    if (state != null) {
                        if (city != null) fullAddress.append(", ");
                        fullAddress.append(state);
                    }
                    if (country != null) {
                        if (city != null || state != null) fullAddress.append(", ");
                        fullAddress.append(country);
                    }
                }
                
                Log.d("ShadowShield", "Address found: " + fullAddress.toString());
                return fullAddress.toString();
            } else {
                Log.w("ShadowShield", "No address found for location");
                return null;
            }
        } catch (IOException e) {
            Log.e("ShadowShield", "Geocoder error: " + e.getMessage());
            return null;
        } catch (SecurityException e) {
            Log.e("ShadowShield", "Permission denied for geocoding: " + e.getMessage());
            return null;
        } catch (Exception e) {
            Log.e("ShadowShield", "Error getting address: " + e.getMessage());
            return null;
        }
    }

    public static void triggerSOS(Context context) {

        Log.d("ShadowShield", "SOS TRIGGERED");

        // Register SMS status receivers
        registerSMSReceivers(context);

        // Step 1: Get current location with high accuracy
        LocationHelper.getCurrentLocation(context, (latitude, longitude) -> {

            Log.d("ShadowShield", "Location captured - Lat: " + latitude + ", Lng: " + longitude);

            // Create multiple map links for better compatibility
            String googleMapsLink = "https://www.google.com/maps?q=" + 
                    latitude + "," + longitude;
            
            // Alternative map services
            String appleMapsLink = "http://maps.apple.com/?q=" + 
                    latitude + "," + longitude;

            // Get reverse geocoded address
            String streetAddress = getAddressFromLocation(context, latitude, longitude);
            
            // Get device and network information
            String deviceInfo = getDeviceInfo();
            String batteryInfo = getBatteryInfo(context);
            String networkInfo = getNetworkInfo(context);
            String timestamp = getCurrentTimestamp();

            // Step 2: Get emergency contacts
            List<String> contacts =
                    EmergencyContactsManager.getContacts(context);

            if (contacts == null || contacts.isEmpty()) {
                Log.d("ShadowShield", "No emergency contacts found.");
                return;
            }

            // Filter valid phone numbers
            List<String> validNumbers = new ArrayList<>();
            for (String number : contacts) {
                if (number != null && !number.trim().isEmpty()) {
                    String cleanedNumber = number.replaceAll("[^0-9+]", "");
                    if (cleanedNumber.length() >= 7) {
                        validNumbers.add(cleanedNumber);
                    }
                }
            }

            if (validNumbers.isEmpty()) {
                Log.e("ShadowShield", "No valid phone numbers found");
                return;
            }

            // Step 3: Send SMS to each valid contact
            for (String number : validNumbers) {

                Log.d("ShadowShield", "Preparing SMS to: " + number);

                // Build comprehensive emergency message with all details
                StringBuilder messageBuilder = new StringBuilder();
                
                messageBuilder.append("🚨 EMERGENCY ALERT 🚨\n");
                messageBuilder.append(timestamp).append("\n\n");
                messageBuilder.append("I need help. My current location is:\n\n");
                
                if (streetAddress != null && !streetAddress.isEmpty()) {
                    messageBuilder.append("🏠 ADDRESS:\n");
                    messageBuilder.append(streetAddress).append("\n\n");
                }
                
                messageBuilder.append("🗺️ MAPS:\n");
                messageBuilder.append(googleMapsLink).append("\n\n");
                
                messageBuilder.append("📱 STATUS:\n");
                messageBuilder.append("Battery: ").append(batteryInfo).append("\n");
                messageBuilder.append("Network: ").append(networkInfo).append("\n\n");
                
                messageBuilder.append("Sent from Shadow Shield.");
                
                String message = messageBuilder.toString();

                try {
                    SmsManager smsManager = SmsManager.getDefault();
                    
                    if (smsManager == null) continue;

                    ArrayList<String> messageParts = smsManager.divideMessage(message);
                    int requestCode = number.hashCode() & 0x7FFFFFFF;

                    Intent sentIntent = new Intent(SMS_SENT_ACTION);
                    PendingIntent sentPI = PendingIntent.getBroadcast(
                            context,
                            requestCode,
                            sentIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );

                    Intent deliveredIntent = new Intent(SMS_DELIVERED_ACTION);
                    PendingIntent deliveredPI = PendingIntent.getBroadcast(
                            context,
                            requestCode,
                            deliveredIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );

                    smsManager.sendMultipartTextMessage(
                            number,
                            null,
                            messageParts,
                            new ArrayList<PendingIntent>() {{ add(sentPI); }},
                            new ArrayList<PendingIntent>() {{ add(deliveredPI); }}
                    );

                    Log.d("ShadowShield", "SMS queued for: " + number);

                } catch (Exception e) {
                    Log.e("ShadowShield", "SMS sending failed for: " + number, e);
                }
            }
            
            // Final confirmation toast removed for stealth as per user request
            Log.d("ShadowShield", "SOS alert process completed silently");
        });
    }
}