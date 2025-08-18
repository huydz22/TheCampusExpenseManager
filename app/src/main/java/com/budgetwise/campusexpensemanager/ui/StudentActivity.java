package com.budgetwise.campusexpensemanager.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.budgetwise.campusexpensemanager.R;
import com.budgetwise.campusexpensemanager.utils.ValidationUtils;

public class StudentActivity extends AppCompatActivity {

	private EditText passwordInput;
	private Button checkButton;
	private TextView resultText;
	private DynamicGradientView dynamicGradientView;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_student);

		passwordInput = findViewById(R.id.input_password);
		checkButton = findViewById(R.id.button_check);
		resultText = findViewById(R.id.text_result);
		dynamicGradientView = findViewById(R.id.dynamic_gradient_background);

		if (dynamicGradientView != null) {
			dynamicGradientView.startAnimation();
		}

		checkButton.setOnClickListener(v -> {
			String password = passwordInput.getText().toString().trim();

			passwordInput.setError(null);
			resultText.setText("");

			if (password.isEmpty()) {
				passwordInput.setError("Password is required");
				return;
			}

			boolean strong = ValidationUtils.isValidPassword(password);
			if (strong) {
				resultText.setText("Strong password ✔");
				resultText.setTextColor(getResources().getColor(android.R.color.holo_green_light));
			} else {
				resultText.setText("Weak password ✖\n(Need at least 1 uppercase and 1 special character)");
				resultText.setTextColor(getResources().getColor(android.R.color.holo_red_light));
			}
		});
	}
}


